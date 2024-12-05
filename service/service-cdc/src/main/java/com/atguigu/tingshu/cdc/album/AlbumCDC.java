package com.atguigu.tingshu.cdc.album;

import lombok.Data;
import javax.persistence.Column;

@Data
public class AlbumCDC {
    @Column(name = "id")
    public Long id;
}
