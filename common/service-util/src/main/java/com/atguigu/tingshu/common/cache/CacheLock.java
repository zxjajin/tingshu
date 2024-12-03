package com.atguigu.tingshu.common.cache;

import cn.hutool.core.util.RandomUtil;
import com.atguigu.tingshu.common.constant.RedisConstant;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;


/**
 * 自定义注解：用于实现分布式锁和缓存
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheLock {
    /**
     * Redis 缓存的 key 前缀
     */
    String cachePrefix();

    /**
     * 分布式锁的 key 前缀
     */
    String lockPrefix();

    /**
     * 缓存的过期时间，默认60秒
     */
    long cacheExpire() default RedisConstant.CACHE_TIMEOUT;

    /**
     * 分布式锁的过期时间，默认10秒
     */
    long lockExpire() default 10;

    /**
     * 时间单位，默认为秒
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 自定义参数SpEL表达式，用于动态生成Key
     */
    String key() default "";
}
