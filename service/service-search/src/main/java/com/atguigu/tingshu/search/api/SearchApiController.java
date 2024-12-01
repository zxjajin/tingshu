package com.atguigu.tingshu.search.api;

import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.search.AlbumInfoIndex;
import com.atguigu.tingshu.query.search.AlbumIndexQuery;
import com.atguigu.tingshu.search.service.SearchService;
import com.atguigu.tingshu.vo.search.AlbumInfoIndexVo;
import com.atguigu.tingshu.vo.search.AlbumSearchResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Tag(name = "搜索专辑管理")
@RestController
@RequestMapping("api/search")
@SuppressWarnings({"all"})
public class SearchApiController {

    @Autowired
    private SearchService searchService;

    /**
     * 上架专辑-该接口仅用于测试
     *
     * @param albumId
     * @return
     */
    @Operation(summary = "上架专辑-该接口仅用于测试")
    @GetMapping("/albumInfo/upperAlbum/{albumId}")
    public Result upperAlbum(@PathVariable Long albumId) {
        searchService.upperAlbum(albumId);
        return Result.ok();
    }

    /**
     * 下架专辑
     *
     * @param albumId
     * @return
     */
    @Operation(summary = "下架专辑")
    @GetMapping("/albumInfo/lowerAlbum/{albumId}")
    public Result lowerAlbum(@PathVariable Long albumId) {
        searchService.lowerAlbum(albumId);
        return Result.ok();
    }

    /**
     * 根据关键词检索
     *
     * @param queryVo
     * @return
     * @throws IOException
     */
    @Operation(summary = "专辑搜索列表")
    @PostMapping("/albumInfo")
    public Result<AlbumSearchResponseVo> search(@RequestBody AlbumIndexQuery queryVo) throws IOException {
        //  调用服务层方法.
        AlbumSearchResponseVo albumSearchResponseVo = searchService.search(queryVo);
        return Result.ok(albumSearchResponseVo);
    }

    /**
     * 查询分类下热门专辑
     *
     * @param category1Id
     * @return
     */
    @Operation(summary = "查询分类下热门专辑")
    @GetMapping("/albumInfo/channel/{category1Id}")
    public Result<List<Map<String, Object>>> getChannel(@PathVariable Long category1Id) {
        List<Map<String, Object>> list = searchService.getTop6BaseCategory3(category1Id);
        return Result.ok(list);
    }

    /**
     * 关键字自动补全
     *
     * @param keyword
     * @return
     */
    @Operation(summary = "关键字自动补全")
    @GetMapping("/albumInfo/completeSuggest/{keyword}")
    public Result<List<String>> completeSuggest(@PathVariable String keyword) {
        List<String> list = searchService.completeSuggest(keyword);
        return Result.ok(list);
    }

    /**
     * 改接口仅用于测试，手动更新排行数据；后续改为定时更新（分布式任务调度框架实现）
     *
     * @return
     */
    @Operation(summary = "更新所有分类下排行榜-手动调用")
    @GetMapping("/albumInfo/updateLatelyAlbumRanking")
    public Result updateLatelyAlbumRanking() {
        searchService.updateLatelyAlbumRanking();
        return Result.ok();
    }

    /**
     * 获取排行榜
     * @param category1Id
     * @param dimension
     * @return
     */
    @Operation(summary = "获取排行榜")
    @GetMapping("/albumInfo/findRankingList/{category1Id}/{dimension}")
    public Result<List<AlbumInfoIndexVo>> findRankingList(@PathVariable("category1Id") Long category1Id, @PathVariable("dimension") String dimension){
        List<AlbumInfoIndexVo> albumInfoVoList = searchService.findRankingList(category1Id,dimension);
        return Result.ok(albumInfoVoList);

    }


}

