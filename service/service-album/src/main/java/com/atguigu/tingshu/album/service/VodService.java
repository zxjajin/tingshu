package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;

public interface VodService {
    /**
     * 根据媒体文件id查询媒体信息
     * @param mediaFileId
     * @return
     */
    public TrackMediaInfoVo DescribeMediaInfos(String mediaFileId);
}
