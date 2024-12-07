package com.atguigu.tingshu.cdc.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import top.javatool.canal.client.annotation.CanalTable;
import top.javatool.canal.client.handler.EntryHandler;

/**
 * Change Data Capture数据变更捕获
 */
@Slf4j
@Component
@CanalTable("user_info") //监听变更表
public class UserCdcHandler implements EntryHandler<UserCDC> {

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 新增操作：
     *
     * @param userCDC 新增记录封装Java对象
     */
    @Override
    public void insert(UserCDC userCDC) {
        log.info("监听到Canal服务端新增操作：{}", userCDC);
    }

    /**
     * 更新操作
     *
     * @param before 更新前记录封装Java对象
     * @param after  更新后记录封装Java对象
     */
    @Override
    public void update(UserCDC before, UserCDC after) {
        log.info("监听到Canal服务端修改操作：{}", after);
        redisTemplate.delete("userInfo:" + after.getId());
    }

    /**
     * 删除操作
     *
     * @param userCDC 删除前记录
     */
    @Override
    public void delete(UserCDC userCDC) {
        log.info("监听到Canal服务端删除操作：{}", userCDC);
        redisTemplate.delete("userInfo:" + userCDC.getId());
    }
}
