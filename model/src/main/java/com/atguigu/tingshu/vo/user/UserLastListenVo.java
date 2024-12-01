package com.atguigu.tingshu.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author ajin
 * @create 2024-12-01 11:20
 */
@Data
public class UserLastListenVo {
    @Schema(description = "专辑id")
    private Long albumId;

    @Schema(description = "声音id，声音id为0时，浏览的是专辑")
    private Long trackId;
}
