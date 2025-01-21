package com.atguigu.tingshu.order.service;

import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.vo.order.OrderInfoVo;
import com.atguigu.tingshu.vo.order.TradeVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public interface OrderInfoService extends IService<OrderInfo> {


    /**
     * 订单确认
     *
     * @param userId
     * @param tradeVo
     * @return
     */
    OrderInfoVo trade(Long userId, TradeVo tradeVo);

    /**
     * 订单提交及可能存在余额支付
     *
     * @param orderInfoVo
     * @return
     */
    Map<String, String> submitOrder(Long userId, OrderInfoVo orderInfoVo);

    OrderInfo saveOrder(Long userId, OrderInfoVo orderInfoVo);

    void sendDealyMessage(String toString, int i, TimeUnit seconds);

    /**
     * 获取订单信息
     *
     * @param userId
     * @param orderNo
     * @return
     */
    OrderInfo getOrderInfo(Long userId, String orderNo);

    /**
     * 分页获取用户订单列表
     *
     * @param pageInfo
     * @param userId
     * @return
     */
    Page<OrderInfo> getUserOrderByPage(Page<OrderInfo> pageInfo, Long userId);
}
