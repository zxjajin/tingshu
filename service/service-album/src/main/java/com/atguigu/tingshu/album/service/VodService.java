package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;

public interface VodService {
    /**
     * 根据媒体文件id查询媒体信息
     * @param mediaFileId
     * @return
     */
     TrackMediaInfoVo DescribeMediaInfos(String mediaFileId);

    /**
     * 删除云点播媒体文件
     * @param mediaFileId
     */
    void deleteMedia(String mediaFileId);
}
