package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.AlbumInfoService;
import com.atguigu.tingshu.common.login.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.prometheus.client.Summary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "专辑管理")
@RestController
@RequestMapping("api/album")
@SuppressWarnings({"all"})
@Slf4j
public class AlbumInfoApiController {

    @Autowired
    private AlbumInfoService albumInfoService;

    /**该接口必须登录才能访问
     * 新增专辑
     *
     * @return
     */
    @GuiguLogin
    @Operation(summary = "新增专辑")
    @PostMapping("/albumInfo/saveAlbumInfo")
    public Result saveAlbumInfo(@RequestBody @Validated AlbumInfoVo albumInfoVo) {
        Long userId = AuthContextHolder.getUserId();
        albumInfoService.saveAlbumInfo(albumInfoVo, userId);
        return Result.ok();
    }

    /**
     *  该接口必须登录才能访问
     * 查询用户专辑列表
     * @param page
     * @param limit
     * @param query
     * @return
     */
    @GuiguLogin
    @Operation(summary = "查询用户专辑列表")
    @PostMapping("/albumInfo/findUserAlbumPage/{page}/{limit}")
    public Result<Page<AlbumListVo>> getUserAlbumPage(@PathVariable Long page, @PathVariable Long limit,@RequestBody AlbumInfoQuery query){
        Long userId = AuthContextHolder.getUserId();
        query.setUserId(userId);
        Page<AlbumListVo> pageInfo = new Page<>(page, limit);
        pageInfo = albumInfoService.getUserAlbumPage(pageInfo, query);
        return Result.ok(pageInfo);
    }

    /**
     * 删除专辑  该接口必须登录才能访问
     * @param id
     * @return
     */
    @GuiguLogin
    @Operation(summary = "删除专辑")
    @DeleteMapping("/albumInfo/removeAlbumInfo/{id}")
    public Result removeAlbumInfo(@PathVariable Long id) {
        albumInfoService.removeAlbumInfo(id);
        return Result.ok();
    }

    /**
     *  该接口必须登录才能访问
     * 根据ID查询专辑信息
     * @param id
     * @return
     */
//    @GuiguLogin
    @Operation(summary = "根据ID查询专辑信息")
    @GetMapping("/albumInfo/getAlbumInfo/{id}")
    public Result<AlbumInfo> getAlbumInfo(@PathVariable Long id) {
        AlbumInfo albumInfo = albumInfoService.getAlbumInfoFromDB(id);
        return Result.ok(albumInfo);
    }

    /**
     *  该接口必须登录才能访问
     * 专辑修改
     * @param id 专辑ID
     * @param albumInfoVo 修改后专辑信息
     * @return
     */
    @GuiguLogin
    @Operation(summary = "修改专辑")
    @PutMapping("/albumInfo/updateAlbumInfo/{id}")
    public Result updateAlbumInfo(@PathVariable("id") Long id, @RequestBody AlbumInfoVo albumInfoVo){
        albumInfoService.updateAlbumInfo(id, albumInfoVo);
        return Result.ok();
    }

    /**
     *  该接口必须登录才能访问
     * 获取当前用户全部专辑列表
     * @return
     */
    @GuiguLogin
    @Operation(summary = "获取当前用户全部专辑列表")
    @GetMapping("/albumInfo/findUserAllAlbumList")
    public Result<List<AlbumInfo>> findUserAllAlbumList(){
        Long userId = AuthContextHolder.getUserId();
        List<AlbumInfo> albumInfoList = albumInfoService.findUserAllAlbumList(userId);
        return Result.ok(albumInfoList);
    }

    /**
     * 根据专辑ID获取专辑统计信息
     *
     * @param albumId
     * @return
     */
    @Operation(summary = "根据专辑ID获取专辑统计信息")
    @GetMapping("/albumInfo/getAlbumStatVo/{albumId}")
    public Result<AlbumStatVo> getAlbumStatVo(@PathVariable Long albumId) {
        AlbumStatVo statVo = albumInfoService.getAlbumStatVo(albumId);
        return Result.ok(statVo);
    }
}

