package com.atguigu.tingshu.common.cache;

import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class CacheLockAspect {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Around("@annotation(cacheLock)")
    public Object around(ProceedingJoinPoint joinPoint, CacheLock cacheLock) throws Throwable {
        String key = generateKey(joinPoint, cacheLock);
        String cacheKey = cacheLock.cachePrefix() + key;
        String lockKey = cacheLock.lockPrefix() + key;

        // 1. 先从缓存中获取数据
        Object cacheValue = redisTemplate.opsForValue().get(cacheKey);
        if (cacheValue != null) {
            log.info("缓存命中，返回缓存数据 key: {}", cacheKey);
            return cacheValue;
        }

        // 2. 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(cacheLock.lockExpire(), TimeUnit.SECONDS)) {
                // 3. 再次检查缓存，避免缓存击穿
                cacheValue = redisTemplate.opsForValue().get(cacheKey);
                if (cacheValue != null) {
                    return cacheValue;
                }

                // 4. 执行业务逻辑
                Object result = joinPoint.proceed();

                // 5. 如果返回结果为空，设置短期缓存，防止穿透
                if (result == null) {
                    redisTemplate.opsForValue().set(cacheKey, null, 10, TimeUnit.SECONDS);
                } else {
                    long ttl = RandomUtil.randomLong(500, 8000);
                    // 6. 如果有数据，设置正常的缓存过期时间
                    redisTemplate.opsForValue().set(cacheKey, result, cacheLock.cacheExpire()+ttl, cacheLock.timeUnit());
                }

                return result;
            } else {
                log.warn("获取锁失败，锁被其他线程持有: {}", lockKey);
                Thread.sleep(200); // 自旋等待时间
                return joinPoint.proceed();
            }
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock(); // 释放锁
            }
        }
    }

    /**
     * 生成缓存和锁的Key，支持SpEL表达式
     */
    private String generateKey(ProceedingJoinPoint joinPoint, CacheLock cacheLock) {
        Object[] args = joinPoint.getArgs();

        if (!StringUtils.hasText(cacheLock.key())) {
            String methodName = joinPoint.getSignature().getName();
            String argsString = Arrays.stream(args)
                    .map(arg -> arg != null ? arg.toString() : "null")
                    .collect(Collectors.joining(":"));
            return methodName + "(" + argsString + ")";
        }

        // 解析SpEL表达式
        ExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 1. 获取方法的参数名称
        String[] parameterNames = ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature()).getParameterNames();

        // 2. 将参数名称和值放入上下文
        if (parameterNames != null) {
            for (int i = 0; i < parameterNames.length; i++) {
                context.setVariable(parameterNames[i], args[i]);  // 设置参数名和值
                context.setVariable("arg" + i, args[i]);          // 同时支持arg0,arg1方式
            }
        }

        try {
            // 解析SpEL表达式并生成Key
            String key = parser.parseExpression(cacheLock.key()).getValue(context, String.class);
            if (key == null) {
                log.warn("SpEL表达式返回的Key为null，使用默认Key");
                return "defaultKey";
            }
            return key;
        } catch (Exception e) {
            log.error("SpEL表达式解析失败：{}", e.getMessage());
            return "defaultKey";  // 解析失败时，使用默认Key
        }
    }


}
