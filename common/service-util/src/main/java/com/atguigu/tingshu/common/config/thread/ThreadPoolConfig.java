package com.atguigu.tingshu.common.config.thread;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author ajin
 * @create 2024-10-26 19:09
 */
@Configuration
public class ThreadPoolConfig {

    /**
     * 注册自定义线程池
     *
     * @return
     */
    @Bean
    public ThreadPoolExecutor threadPoolExecutor() {
        //获取逻辑处理器个数
        int processorsCount = Runtime.getRuntime().availableProcessors();
        processorsCount = processorsCount * 2;
        //1.创建线程池对象
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                processorsCount, //核心线程数
                processorsCount, //最大线程数
                0,                //非核心线程空闲时间
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(200),
                Executors.defaultThreadFactory(),  //创建线程工厂对象
                (r, t) -> {
                    //触发自定义拒绝策略，要求任务必须执行
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    //将被拒绝任务，再次尝试提交给线程池执行
                    t.submit(r);
                }
        );
        //2.如果项目启动需要立即处理大量任务，提交将核心线程创建
        threadPoolExecutor.prestartAllCoreThreads();

        return threadPoolExecutor;
    }
}
