package com.atguigu.tingshu.album.mapper;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumTrackListVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TrackInfoMapper extends BaseMapper<TrackInfo> {


    /**
     * 根据条件分页查询用户声音信息 MybatisPlus一旦发现Page对象会自动进行分页
     * @param listVoPage
     * @param trackInfoQuery
     * @return
     */
    Page<TrackListVo> findUserTrackPage(Page<TrackListVo> listVoPage,@Param("vo") TrackInfoQuery trackInfoQuery);

    /**
     * 修改专辑中声音的排序
     * @param albumId
     * @param orderNum
     */
    @Update("update track_info set order_num = order_num-1 where album_id = #{albumId} and order_num > #{orderNum} and is_deleted = 0")
    void updateOrderNum(Long albumId, Integer orderNum);
    /**
     * 根据专辑ID分页查询声音列表
     * @param pageInfo 分页对象
     * @param albumId 专辑ID
     * @return
     */
    Page<AlbumTrackListVo> getUserAlbumTrackPage(Page<AlbumTrackListVo> pageInfo, @Param("albumId") Long albumId);
}
