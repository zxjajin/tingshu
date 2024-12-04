package com.atguigu.tingshu.common.cache;

import cn.hutool.core.util.RandomUtil;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.model.album.AlbumInfo;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author ajin
 * @create 2024-12-03 22:08
 */
@Component
@Aspect
@Slf4j
public class GuiGuCacheAspect {

    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private RedissonClient redissonClient;

    @SneakyThrows //自动对方法体try catch
    @Around("@annotation(guiGuCache)")
    public Object CacheAspect(ProceedingJoinPoint joinPoint, GuiGuCache guiGuCache) {
        try {
            String key = "none";
            Object[] params = joinPoint.getArgs();
            if (params != null && params.length > 0) {
                key = Arrays.stream(params).map(p -> p.toString()).collect(Collectors.joining(":"));
            }
            String dataKey = guiGuCache.prefix() + ":" + key;
            String lockKey = dataKey + RedisConstant.LOCK_SUFFIX;
//            String bloomFilterKey = guiGuCache.bloomFilterKey();  // 布隆过滤器的Key


            // 0. 检查布隆过滤器是否包含数据,是否启用布隆过滤器
//            if(bloomFilterKey != null && !"".equals(bloomFilterKey)) {
//                RBloomFilter<Long> bloomFilter = redissonClient.getBloomFilter(bloomFilterKey);
//                if (!bloomFilter.contains(Long.parseLong(key))) {
//                    log.info("数据不存在于布隆过滤器中，返回空值或做其他处理: {}", key);
//                    return null;  // 数据不存在，直接返回空值或做其他处理
//                }
//            }
            //1.查询缓存
            Object result = redisTemplate.opsForValue().get(dataKey);
            if (result != null) {
                return result;
            }
            //2.没有缓存,开启分布式锁
            RLock lock = redissonClient.getLock(lockKey);
            //2.1开启锁
            lock.lock();
            //2.2重新查询缓存,如果有数据直接返回
            try {
                result = redisTemplate.opsForValue().get(dataKey);
                if (result != null) {
                    return result;
                }
                //3.执行业务 没有缓存，查询数据库
                result = joinPoint.proceed();
                //3.1 如果没有数据,设置较短缓存过期时间，返回空数据
                if (result == null) {
                    redisTemplate.opsForValue().set(dataKey, null, RedisConstant.ALBUM_TEMPORARY_TIMEOUT, TimeUnit.SECONDS);
                    return result;
                }
                //3.2 如果有数据，设置缓存过期时间，返回数据
                long ttl = RandomUtil.randomLong(500, 3600);
                redisTemplate.opsForValue().set(dataKey, result, RedisConstant.ALBUM_TIMEOUT + ttl, TimeUnit.SECONDS);
                return result;
            } finally {
                //4.释放锁
                lock.unlock();
            }
        } catch (Exception e) {
            log.error("[专辑服务]查询专辑信息异常：{}", e);
            //保底处理，查询数据库返回业务数据
            return joinPoint.proceed();
        }
    }

}
