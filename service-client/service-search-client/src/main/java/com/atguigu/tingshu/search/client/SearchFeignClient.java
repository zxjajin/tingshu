package com.atguigu.tingshu.search.client;

import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.search.client.impl.SearchDegradeFeignClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author ajin
 * @create 2025-02-14 21:27
 */
@FeignClient(value = "service-search",path = "/api/search",fallback = SearchDegradeFeignClient.class)
public interface SearchFeignClient {
    /**
     * 更新排行榜
     * @return
     */
    @GetMapping("/albumInfo/updateLatelyAlbumRanking")
     Result updateLatelyAlbumRanking();
}
