package com.atguigu.tingshu.common.cache;

import java.lang.annotation.*;

/**
 * @author ajin
 * @create 2024-12-03 21:35
 */
@Target({ ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface GuiGuCache {

    /**
     * 注解属性：缓存数据前缀、分布式锁Key前缀
     *
     * @return
     */
    String prefix() default "cache";
//    String bloomFilterKey() default "";

}
