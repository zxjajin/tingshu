package com.atguigu.tingshu.cdc.album;

import lombok.Data;

import javax.persistence.Column;

@Data
public class TrackCDC {
    @Column(name = "id")
    public Long id;
    @Column(name ="user_id")
    public Long userId;
}
