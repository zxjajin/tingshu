package com.atguigu.tingshu.search.repositery;

import com.atguigu.tingshu.model.search.AlbumInfoIndex;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * @author ajin
 * @create 2024-10-25 14:26
 */
public interface AlbumInfoIndexRepository extends ElasticsearchRepository<AlbumInfoIndex,Long> {
}
