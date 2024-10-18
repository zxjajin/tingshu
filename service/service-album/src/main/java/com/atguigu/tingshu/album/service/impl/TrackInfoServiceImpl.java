package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.atguigu.tingshu.album.config.VodConstantProperties;
import com.atguigu.tingshu.album.mapper.AlbumInfoMapper;
import com.atguigu.tingshu.album.mapper.TrackInfoMapper;
import com.atguigu.tingshu.album.mapper.TrackStatMapper;
import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.util.UploadFileUtil;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.album.TrackStat;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qcloud.vod.VodUploadClient;
import com.qcloud.vod.model.VodUploadRequest;
import com.qcloud.vod.model.VodUploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class TrackInfoServiceImpl extends ServiceImpl<TrackInfoMapper, TrackInfo> implements TrackInfoService {

	@Autowired
	private TrackInfoMapper trackInfoMapper;
    @Autowired
    private TrackStatMapper trackStatMapper;
    @Autowired
    private AlbumInfoMapper albumInfoMapper;
    @Autowired
    private VodConstantProperties properties;
    @Autowired
    private VodService vodService;
    /**
     * 上传声音
     * @param file
     * @return
     */
    @Override
    public Map<String, String> uploadTrack(MultipartFile file) {
        try {
            //0.微信端上传文件转存到本地暂存区
            String path = UploadFileUtil.uploadTempPath(properties.getTempPath(), file);
            //1.初始化一个上传客户端对象
            VodUploadClient client = new VodUploadClient(properties.getSecretId(), properties.getSecretKey());
            //2.构造上传请求对象
            VodUploadRequest request = new VodUploadRequest();
            request.setMediaFilePath(path);
            //3.调用上传
            VodUploadResponse response = client.upload(properties.getRegion(), request);
            //4.封装返回结果
           if(response!=null){
               Map<String, String> map = new HashMap<>();
               map.put("mediaFileId", response.getFileId());
               map.put("mediaUrl", response.getMediaUrl());
               return map;
           }
           return null;
        } catch (Exception e) {
            log.error("[云点播上传文件失败：]{}", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 保存声音信息
     * @param trackInfoVo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTrackInfo(Long userId,@Validated TrackInfoVo trackInfoVo) {
        //1.将VO转为实体类
        TrackInfo trackInfo = BeanUtil.copyProperties(trackInfoVo, TrackInfo.class);
        trackInfo.setUserId(userId);
        //声音状态默认设置为通过，正常应该有审核是否通过
        trackInfo.setStatus(SystemConstant.TRACK_STATUS_PASS);
        //声音来源默认为用户原创
        trackInfo.setSource(SystemConstant.TRACK_SOURCE_USER);
        //1.5 设置声音序号 根据专辑ID查询专辑得到该专辑下已有声音数量
        AlbumInfo albumInfo = albumInfoMapper.selectById(trackInfo.getAlbumId());
        trackInfo.setOrderNum(albumInfo.getIncludeTrackCount() + 1);

        //2.  查询声音文件信息(音频大小、类型、时长)
        TrackMediaInfoVo trackMediaInfoVo = vodService.DescribeMediaInfos(trackInfo.getMediaFileId());
        //3.保存信息
        if(trackMediaInfoVo!=null){
            trackInfo.setMediaSize(trackMediaInfoVo.getSize());
            trackInfo.setMediaType(trackMediaInfoVo.getType());
            trackInfo.setMediaUrl(trackMediaInfoVo.getMediaUrl());
            trackInfo.setMediaDuration(BigDecimal.valueOf(trackMediaInfoVo.getDuration()));
        }
        trackInfoMapper.insert(trackInfo);
        //4.更新专辑（专辑包含声音数量）
        albumInfo.setIncludeTrackCount(albumInfo.getIncludeTrackCount() + 1);
        albumInfoMapper.updateById(albumInfo);
        //5.保存声音统计信息
        saveTrackStat(trackInfo.getId(),SystemConstant.TRACK_STAT_PLAY);
        saveTrackStat(trackInfo.getId(),SystemConstant.TRACK_STAT_COLLECT);
        saveTrackStat(trackInfo.getId(),SystemConstant.TRACK_STAT_PRAISE);
        saveTrackStat(trackInfo.getId(),SystemConstant.TRACK_STAT_COMMENT);
    }
    public void saveTrackStat(Long trackId,String statType) {
        TrackStat trackStat = new TrackStat();
        trackStat.setTrackId(trackId);
        trackStat.setStatType(statType);
        trackStat.setStatNum(0);
        trackStatMapper.insert(trackStat);
    }

    /**
     * 获取当前用户声音分页列表
     * @param listVoPage
     * @param trackInfoQuery
     * @return
     */
    public Page<TrackListVo> findUserTrackPage(Page<TrackListVo> listVoPage, TrackInfoQuery trackInfoQuery) {
        Page<TrackListVo> page = trackInfoMapper.findUserTrackPage(listVoPage,trackInfoQuery);
        return page;
    }

    /**
     * 修改声音信息
     *
     * @param id          声音ID
     * @param trackInfoVo 变更后声音信息vo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTrackInfo(Long id, TrackInfoVo trackInfoVo) {
        //1.先获取声音信息-得到更新前声音文件唯一标识
        TrackInfo trackInfo = trackInfoMapper.selectById(id);
        String mediaFileId = trackInfo.getMediaFileId();

        BeanUtil.copyProperties(trackInfoVo, trackInfo);

        //2.调用腾讯云点播获取声音媒体信息（时长，类型，文件大小） 更新媒体信息
        if (!mediaFileId.equals(trackInfo.getMediaFileId())) {
            TrackMediaInfoVo trackMediaInfo = vodService.DescribeMediaInfos(trackInfo.getMediaFileId());
            trackInfo.setMediaType(trackMediaInfo.getType());
            trackInfo.setMediaSize(trackMediaInfo.getSize());
            trackInfo.setMediaDuration(BigDecimal.valueOf(trackMediaInfo.getDuration()));
        }

        //3.更新声音信息表
        trackInfoMapper.updateById(trackInfo);
    }

    /**
     * 删除声音信息
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTrackInfo(Long id) {
        //1.根据id查询声音
        TrackInfo trackInfo = trackInfoMapper.selectById(id);
        //2.order_num重新排序
        trackInfoMapper.updateOrderNum(trackInfo.getAlbumId(),trackInfo.getOrderNum());
        //3.删除声音信息
        trackInfoMapper.deleteById(id);
        //4.删除声音统计信息
        trackStatMapper.delete(new LambdaQueryWrapper<TrackStat>().eq(TrackStat::getTrackId,id));
        //5.修改专辑信息中声音数量
        AlbumInfo albumInfo = albumInfoMapper.selectById(trackInfo.getAlbumId());
        albumInfo.setIncludeTrackCount(albumInfo.getIncludeTrackCount() - 1);
        albumInfoMapper.updateById(albumInfo);
        //6.删除云点播声音文件
        vodService.deleteMedia(trackInfo.getMediaFileId());
        //7.TODO 删除声音封面
    }
}
