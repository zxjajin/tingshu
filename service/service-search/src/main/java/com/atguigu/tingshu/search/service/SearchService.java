package com.atguigu.tingshu.search.service;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.atguigu.tingshu.model.search.AlbumInfoIndex;
import com.atguigu.tingshu.model.search.SuggestIndex;
import com.atguigu.tingshu.query.search.AlbumIndexQuery;
import com.atguigu.tingshu.vo.search.AlbumInfoIndexVo;
import com.atguigu.tingshu.vo.search.AlbumSearchResponseVo;

import java.util.List;
import java.util.Map;

public interface SearchService {


    /**
     * 上架专辑到索引库
     *
     * @param albumId
     */
    void upperAlbum(Long albumId);

    /**
     * 下架专辑
     *
     * @param albumId
     */
    void lowerAlbum(Long albumId);

    /**
     * 根据关键字查询
     *
     * @param queryVo
     * @return
     */
    AlbumSearchResponseVo search(AlbumIndexQuery queryVo);

    SearchRequest buildDSL(AlbumIndexQuery queryVo);


    AlbumSearchResponseVo parseResult(SearchResponse<AlbumInfoIndex> response, AlbumIndexQuery queryVo);

    List<Map<String, Object>> getTop6BaseCategory3(Long category1Id);

    void saveSuggestDoc(AlbumInfoIndex albumInfoIndex);

    /**
     * 关键字自动补全
     *
     * @param keyword
     * @return
     */
    List<String> completeSuggest(String keyword);

    /**
     * 解析提词结果
     *
     * @param searchResponse
     * @param suggestName
     * @return
     */
    List<String> parseSugggestResult(SearchResponse<SuggestIndex> searchResponse, String suggestName);

    /**
     * 更新排行数据,从ES中获取不同分类下不同排行列表，存入Redis中hash
     *
     * @return
     */
    void updateLatelyAlbumRanking();
    /**
     * 获取排行榜
     * @param category1Id
     * @param dimension
     * @return
     */
    List<AlbumInfoIndexVo> findRankingList(Long category1Id, String dimension);
}
