package com.atguigu.tingshu.account.service;

import com.atguigu.tingshu.model.account.UserAccount;
import com.atguigu.tingshu.model.account.UserAccountDetail;
import com.atguigu.tingshu.vo.account.AccountLockResultVo;
import com.atguigu.tingshu.vo.account.AccountLockVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Insert;

import java.math.BigDecimal;

public interface UserAccountService extends IService<UserAccount> {


    void saveUserAccount(Long userId);

    /**
     * 查询账户可用余额
     *
     * @return
     */
    BigDecimal getAvailableAmount(Long userId);

    /**
     * 查询账户信息
     *
     * @param userId
     * @return
     */
    UserAccount getUserAccount(Long userId);

    /**
     * 检查及锁定账户余额，验证账户余额是否充足、将部分金额进行锁定
     * @param accountLockVo
     * @param userId
     * @return
     */
    AccountLockResultVo checkAndLock(AccountLockVo accountLockVo, Long userId);

    /**
     * 保存账户变动日志记录
     * @param userId
     * @param title
     * @param tradeType
     * @param amount
     * @param orderNo
     */
    void saveUserAccountDetail(Long userId, String title, String tradeType, BigDecimal amount, String orderNo);

    /**
     * 扣减金额
     *
     * @param orderNo
     */
    void minus(String orderNo);

    /**
     * 解除锁定
     * @param orderNo
     */
    void unlock(String orderNo);


    /**
     * 为指定账户充值
     * @param userId
     * @param rechargeAmount
     */
    void add(Long userId, BigDecimal rechargeAmount);
    /**
     * 查看用户充值记录
     * @param pageParam
     * @param userId
     * @return
     */
    IPage<UserAccountDetail> getUserRechargePage(Page<UserAccountDetail> pageParam, Long userId);

    /**
     * 消费记录
     * @param pageParam
     * @param userId
     * @return
     */
    IPage<UserAccountDetail> getUserConsumePage(Page<UserAccountDetail> pageParam, Long userId);
}
