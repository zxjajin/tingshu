package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

    /**
     * 获取当前用户声音分页列表
     * @param listVoPage
     * @param trackInfoQuery
     * @return
     */
    Page<TrackListVo> findUserTrackPage(Page<TrackListVo> listVoPage, TrackInfoQuery trackInfoQuery);

    /**
     * 修改声音信息
     * @param id
     * @param trackInfoVo
     */
    void updateTrackInfo(Long id, TrackInfoVo trackInfoVo);

    /**
     * 删除声音信息
     * @param id
     */
    void removeTrackInfo(Long id);
}
