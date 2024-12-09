package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.common.login.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumTrackListVo;
import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.atguigu.tingshu.vo.album.TrackStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Tag(name = "声音管理")
@RestController
@RequestMapping("api/album")
@SuppressWarnings({"all"})
@Slf4j
public class TrackInfoApiController {

    @Autowired
    private TrackInfoService trackInfoService;

    /**
     * 该接口必须登录才能访问
     * 上传声音
     *
     * @param file
     * @return
     */
    @GuiguLogin
    @Operation(summary = "上传声音")
    @PostMapping("/trackInfo/uploadTrack")
    public Result<Map<String, String>> uploadTrack(MultipartFile file) {
        Map<String, String> map = trackInfoService.uploadTrack(file);
        return Result.ok(map);
    }

    /**
     * 该接口必须登录才能访问
     * 保存声音信息
     *
     * @param trackInfoVo
     * @return
     */
    @GuiguLogin
    @Operation(summary = "保存声音信息")
    @PostMapping("/trackInfo/saveTrackInfo")
    public Result saveTrackInfo(@RequestBody TrackInfoVo trackInfoVo) {
        //1.获取用户ID
        Long userId = AuthContextHolder.getUserId();
        trackInfoService.saveTrackInfo(userId, trackInfoVo);
        return Result.ok();
    }

    /**
     * 该接口必须登录才能访问
     * 获取当前用户声音分页列表
     *
     * @param page
     * @param limit
     * @param trackInfoQuery
     * @return
     */
    @GuiguLogin
    @Operation(summary = "获取当前用户声音分页列表")
    @PostMapping("/trackInfo/findUserTrackPage/{page}/{limit}")
    public Result<Page<TrackListVo>> findUserTrackPage(@PathVariable("page") Long page, @PathVariable("limit") Long limit, @RequestBody TrackInfoQuery trackInfoQuery) {
        log.info("执行获取当前用户声音分页列表");
        Long userId = AuthContextHolder.getUserId();
        trackInfoQuery.setUserId(userId);
        Page<TrackListVo> listVoPage = new Page<>(page, limit);
        long l = System.currentTimeMillis();
        log.info("{}", l);
        listVoPage = trackInfoService.findUserTrackPage(listVoPage, trackInfoQuery);
        log.info("{}", System.currentTimeMillis());
        log.info("花费时间{}", System.currentTimeMillis() - l);
        return Result.ok(listVoPage);
    }

    /**
     * 查询声音信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "查询声音信息")
    @GetMapping("/trackInfo/getTrackInfo/{id}")
    public Result<TrackInfo> getTrackInfo(@PathVariable("id") Long id) {
        TrackInfo trackInfo = trackInfoService.getById(id);
        return Result.ok(trackInfo);
    }

    /**
     * 修改声音信息
     *
     * @param trackInfoVo
     * @return
     */
    @Operation(summary = "修改声音信息")
    @PutMapping("/trackInfo/updateTrackInfo/{id}")
    public Result updateTrackInfo(@PathVariable("id") Long id, @Validated @RequestBody TrackInfoVo trackInfoVo) {
        trackInfoService.updateTrackInfo(id, trackInfoVo);
        return Result.ok();
    }

    /**
     * 删除声音信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "删除声音信息")
    @DeleteMapping("/trackInfo/removeTrackInfo/{id}")
    public Result removeTrackInfo(@PathVariable("id") Long id) {
        trackInfoService.removeTrackInfo(id);
        return Result.ok();
    }

    /**
     * @param albumId
     * @param page
     * @param limit
     * @return
     */
    @GuiguLogin(required = false) //如果登录就会获取到用户ID
    @Operation(summary = "查询当前用户查看专辑声音分页列表")
    @GetMapping("/trackInfo/findAlbumTrackPage/{albumId}/{page}/{limit}")
    public Result<Page<AlbumTrackListVo>> getUserAlbumTrackPage(@PathVariable Long albumId, @PathVariable Integer page, @PathVariable Integer limit) {
        //1.获取用户ID（可以有，可能没有）
        Long userId = AuthContextHolder.getUserId();
        //2.构建MP分页对象
        Page<AlbumTrackListVo> pageInfo = new Page<>(page, limit);
        pageInfo = trackInfoService.getUserAlbumTrackPage(pageInfo, userId, albumId);
        return Result.ok(pageInfo);
    }

    /**
     * 根据声音ID，获取声音统计信息
     *
     * @param trackId
     * @return
     */
    @Operation(summary = "根据声音ID，获取声音统计信息")
    @GetMapping("/trackInfo/getTrackStatVo/{trackId}")
    public Result<TrackStatVo> getTrackStatVo(@PathVariable Long trackId) {
        return Result.ok(trackInfoService.getTrackStatVo(trackId));
    }

    /**
     * 查询当前用户分集购买声音列表
     *
     * @param trackId
     * @return 分集对象包含（名称，价格，数量）
     */
    @GuiguLogin
    @GetMapping("/trackInfo/findUserTrackPaidList/{trackId}")
    @Operation(summary = "查询当前用户分集购买声音列表")
    public Result<List<Map<String, Object>>> getUserTrackWaitPayList(@PathVariable Long trackId) {
        Long userId = AuthContextHolder.getUserId();
        List<Map<String, Object>> list = trackInfoService.getUserTrackWaitPayList(userId, trackId);
        return Result.ok(list);
    }

    /**
     * 查询当前用户待购声音列表-用于渲染声音结算页面
     *
     * @param trackId
     * @param trackCount
     * @return
     */
    @Operation(summary = "查询当前用户待购声音列表-用于渲染声音结算页面")
    @GuiguLogin
    @GetMapping("/trackInfo/findPaidTrackInfoList/{trackId}/{trackCount}")
    public Result<List<TrackInfo>> getWaitPayTrackInfoList(@PathVariable Long trackId, @PathVariable Integer trackCount) {
        Long userId = AuthContextHolder.getUserId();
        List<TrackInfo> list = trackInfoService.getWaitPayTrackInfoList(userId, trackId, trackCount);
        return Result.ok(list);
    }
}

