package com.atguigu.tingshu.album.mapper;

import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AlbumInfoMapper extends BaseMapper<AlbumInfo> {

    /**
     * 根据条件查询专辑列表  MybatisPlus一旦发现Page对象会自动进行分页
     * @param pageInfo
     * @param albumInfoQuery
     * @return
     */
    Page<AlbumListVo> getUserAlbumByPage(Page<AlbumListVo> pageInfo,@Param("vo") AlbumInfoQuery albumInfoQuery);

    /**
     * 根据id查询专辑信息自动封装专辑属性值关系列表
     * @param id
     * @return
     */
    AlbumInfo getAlbumInfo(@Param("id") Long id);

    AlbumStatVo getAlbumStatVo(@Param("albumId") Long albumId);
}
