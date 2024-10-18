package com.atguigu.tingshu.account.service;

import com.atguigu.tingshu.model.account.UserAccount;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Insert;

public interface UserAccountService extends IService<UserAccount> {


    void saveUserAccount(Long userId);
}
