package com.atguigu.tingshu.cdc.user;

import lombok.Data;

import javax.persistence.Column;
import java.util.Date;


@Data
public class UserCDC {

    @Column(name = "id")
    private Long id;


    //@Column(name = "phone")
    //private String phone;
    //
    //@Column(name = "wx_open_id")
    //private String wxOpenId;
    //
    //@Column(name = "nickname")
    //private String nickname;
    //
    //@Column(name = "avatar_url")
    //private String avatarUrl;
    //
    //@Column(name = "is_vip")
    //private Integer isVip;
    //
    //@Column(name = "vip_expire_time")
    //private Date vipExpireTime;
    //
    //@Column(name = "gender")
    //private Integer gender;
    //
    //@Column(name = "birthday")
    //private Date birthday;


}
