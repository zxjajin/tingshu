package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface TrackInfoService extends IService<TrackInfo> {

    /**
     * 上传声音
     * @param file
     * @return
     */
    Map<String, String> uploadTrack(MultipartFile file);

    /**
     * 保存声音信息
     * @param trackInfoVo
     * @return
     */
    void saveTrackInfo(Long userId,TrackInfoVo trackInfoVo);

    /**
     * 更新声音统计信息
     * @param statType
     */
     void saveTrackStat(Long trackId,String statType);
}
