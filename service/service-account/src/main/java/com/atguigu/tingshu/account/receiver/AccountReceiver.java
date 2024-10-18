package com.atguigu.tingshu.account.receiver;

import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.constant.KafkaConstant;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * @author ajin
 * @create 2024-10-18 22:39
 */
@Component
public class AccountReceiver {
    @Autowired
    private UserAccountService userAccountService;

    /**
     * 监听信息并添加账户信息
     * @param record
     */
    @KafkaListener(topics = KafkaConstant.QUEUE_USER_REGISTER)
    public void initUserAccount(ConsumerRecord<String,String> record)
    {
        String userId = record.value();
        if (StringUtils.isEmpty(userId)){
            return;
        }
        userAccountService.saveUserAccount(Long.valueOf(userId));
    }
}
