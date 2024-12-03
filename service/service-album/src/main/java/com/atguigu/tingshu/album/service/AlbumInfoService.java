package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface AlbumInfoService extends IService<AlbumInfo> {


    /**
     * 新增专辑
     *
     * @return
     */
    void saveAlbumInfo(AlbumInfoVo albumInfoVo, Long userId);

    /**
     * 新增专辑统计信息
     *
     * @param albumId  专辑ID
     * @param statType 统计类型
     */
    void saveAlbumStat(Long albumId, String statType);

    /**
     * 查询用户专辑列表
     *
     * @param pageInfo 分页信息
     * @param query    查询条件
     * @return
     */
    Page<AlbumListVo> getUserAlbumPage(Page<AlbumListVo> pageInfo, AlbumInfoQuery query);

    /**
     * 删除专辑
     *
     * @param id 专辑ID
     */
    void removeAlbumInfo(Long id);

    /**
     * 根据ID查询专辑信息
     *
     * @param id
     * @return
     */
    AlbumInfo getAlbumInfo(Long id);
    AlbumInfo getAlbumInfoFromDB(Long id);

    /**
     * 专辑修改
     *
     * @param id          专辑ID
     * @param albumInfoVo 修改后专辑信息
     * @return
     */
    void updateAlbumInfo(Long id, AlbumInfoVo albumInfoVo);

    /**
     * 获取当前用户全部专辑列表
     *
     * @param userId
     * @return
     */
    List<AlbumInfo> findUserAllAlbumList(Long userId);

    /**
     * 根据专辑ID获取专辑统计信息
     *
     * @param albumId
     * @return
     */
    AlbumStatVo getAlbumStatVo(Long albumId);
}
