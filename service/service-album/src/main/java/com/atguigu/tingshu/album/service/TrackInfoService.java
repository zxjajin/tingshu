package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumTrackListVo;
import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.atguigu.tingshu.vo.album.TrackStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface TrackInfoService extends IService<TrackInfo> {

    /**
     * 上传声音
     *
     * @param file
     * @return
     */
    Map<String, String> uploadTrack(MultipartFile file);

    /**
     * 保存声音信息
     *
     * @param trackInfoVo
     * @return
     */
    void saveTrackInfo(Long userId, TrackInfoVo trackInfoVo);

    /**
     * 更新声音统计信息
     *
     * @param statType
     */
    void saveTrackStat(Long trackId, String statType);

    /**
     * 获取当前用户声音分页列表
     *
     * @param listVoPage
     * @param trackInfoQuery
     * @return
     */
    Page<TrackListVo> findUserTrackPage(Page<TrackListVo> listVoPage, TrackInfoQuery trackInfoQuery);

    /**
     * 修改声音信息
     *
     * @param id
     * @param trackInfoVo
     */
    void updateTrackInfo(Long id, TrackInfoVo trackInfoVo);

    /**
     * 删除声音信息
     *
     * @param id
     */
    void removeTrackInfo(Long id);

    /**
     * 根据用户登录情况，查询当前专辑某页中声音列表付费情况
     *
     * @param pageInfo
     * @param userId
     * @param albumId
     * @return
     */
    Page<AlbumTrackListVo> getUserAlbumTrackPage(Page<AlbumTrackListVo> pageInfo, Long userId, Long albumId);

    /**
     * 更新声音统计信息
     *
     * @param albumId
     * @param trackId
     * @param statType
     * @param count
     */
    void updateStat(Long albumId, Long trackId, String statType, Integer count);

    /**
     * 根据声音ID，查询声音统计信息
     *
     * @param trackId
     * @return
     */
    TrackStatVo getTrackStatVo(Long trackId);

    /**
     * 查询当前用户分集购买声音列表
     *
     * @param userId
     * @param trackId
     * @return 分集对象包含（名称，价格，数量）
     */
    List<Map<String, Object>> getUserTrackWaitPayList(Long userId, Long trackId);


    /**
     * 根据声音ID+声音数量 获取下单付费声音列表
     * @param trackId
     * @param trackCount
     * @return
     */
    List<TrackInfo> getWaitPayTrackInfoList(Long userId, Long trackId, Integer trackCount);
}
