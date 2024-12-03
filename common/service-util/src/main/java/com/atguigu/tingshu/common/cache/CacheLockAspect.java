package com.atguigu.tingshu.common.cache;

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

import java.util.concurrent.TimeUnit;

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
                    // 6. 如果有数据，设置正常的缓存过期时间
                    redisTemplate.opsForValue().set(cacheKey, result, cacheLock.cacheExpire(), cacheLock.timeUnit());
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
        if (!StringUtils.hasText(cacheLock.key())) {
            Object[] args = joinPoint.getArgs();
            return args[0].toString();  // 默认使用第一个参数作为key
        }
        ExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();
        Object[] args = joinPoint.getArgs();
        context.setVariable("arg0", args[0]);  // 默认设置第一个参数为 arg0
        return parser.parseExpression(cacheLock.key()).getValue(context, String.class);
    }
}
