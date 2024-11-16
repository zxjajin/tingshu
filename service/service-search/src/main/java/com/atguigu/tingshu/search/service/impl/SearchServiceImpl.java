package com.atguigu.tingshu.search.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.NestedQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.atguigu.tingshu.album.AlbumInfoFeignClient;
import com.atguigu.tingshu.model.album.AlbumAttributeValue;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.atguigu.tingshu.model.search.AlbumInfoIndex;
import com.atguigu.tingshu.model.search.AttributeValueIndex;
import com.atguigu.tingshu.query.search.AlbumIndexQuery;
import com.atguigu.tingshu.search.repositery.AlbumInfoIndexRepository;
import com.atguigu.tingshu.search.service.SearchService;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.search.AlbumInfoIndexVo;
import com.atguigu.tingshu.vo.search.AlbumSearchResponseVo;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;


@Slf4j
@Service
@SuppressWarnings({"all"})
public class SearchServiceImpl implements SearchService {


    @Autowired
    private AlbumInfoIndexRepository esRepository;
    @Autowired
    private ElasticsearchClient elasticsearchClient;
    @Autowired
    private AlbumInfoFeignClient albumInfoFeignClient;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private ThreadPoolExecutor threadPoolExecutor;

    //专辑索引库名称
    private static final String INDEX_NAME = "albuminfo";

    /**
     * 上架专辑到索引库
     *
     * @param albumId
     */
    @Override
    public void upperAlbum(Long albumId) {
        AlbumInfoIndex albumInfoIndex = new AlbumInfoIndex();
        CompletableFuture<AlbumInfo> albumInfoCompletableFuture = CompletableFuture.supplyAsync(() -> {
            //1.专辑服务openFeign远程调用
            AlbumInfo albumInfo = albumInfoFeignClient.getAlbumInfo(albumId).getData();
            Assert.notNull(albumInfo, "专辑不存在");
            BeanUtil.copyProperties(albumInfo, albumInfoIndex);
            List<AlbumAttributeValue> albumAttributeValueVoList = albumInfo.getAlbumAttributeValueVoList();
            if (CollectionUtil.isNotEmpty(albumAttributeValueVoList)) {
                List<AttributeValueIndex> attributeValueIndices = albumAttributeValueVoList.stream().map(attributeValue -> {
                    return BeanUtil.copyProperties(attributeValue, AttributeValueIndex.class);
                }).collect(Collectors.toList());
                albumInfoIndex.setAttributeValueIndexList(attributeValueIndices);
            }
            return albumInfo;
        }, threadPoolExecutor);

        CompletableFuture<Void> categoryCompletableFuture = albumInfoCompletableFuture.thenAcceptAsync(albumInfo -> {
            BaseCategoryView categoryView = albumInfoFeignClient.getCategoryView(albumInfo.getCategory3Id()).getData();
            Assert.notNull(categoryView, "分类不存在");
            albumInfoIndex.setCategory1Id(categoryView.getCategory1Id());
            albumInfoIndex.setCategory2Id(categoryView.getCategory2Id());
        }, threadPoolExecutor);

        CompletableFuture<Void> userCompletableFuture = albumInfoCompletableFuture.thenAcceptAsync(albumInfo -> {
            //2.用户服务远程调用
            UserInfoVo userInfoVo = userFeignClient.getUserInfoVoByUserId(albumInfo.getUserId()).getData();
            Assert.notNull(userInfoVo, "用户信息不存在");
            albumInfoIndex.setAnnouncerName(userInfoVo.getNickname());
        }, threadPoolExecutor);
        CompletableFuture.allOf(albumInfoCompletableFuture, categoryCompletableFuture, userCompletableFuture).join();
        //3. 手动随机生成统计值，为索引库文档对象中相关属性赋值
        int num1 = new Random().nextInt(1000);
        int num2 = new Random().nextInt(800);
        int num3 = new Random().nextInt(500);
        int num4 = new Random().nextInt(100);
        albumInfoIndex.setPlayStatNum(num1);
        albumInfoIndex.setSubscribeStatNum(num2);
        albumInfoIndex.setBuyStatNum(num3);
        albumInfoIndex.setCommentStatNum(num4);

        double hotScore = num1 * 0.1 + num2 * 0.2 + num3 * 0.4 + num4 * 0.3;
        albumInfoIndex.setHotScore(hotScore);

        //4.保存到索引库
        esRepository.save(albumInfoIndex);

    }

    /**
     * 下架专辑
     *
     * @param albumId
     */
    @Override
    public void lowerAlbum(Long albumId) {
        esRepository.deleteById(albumId);
    }

    /**
     * 根据关键字、分类ID、属性/属性值进行专辑检索
     *
     * @param queryVo
     * @return
     */
    @Override
    public AlbumSearchResponseVo search(AlbumIndexQuery queryVo) {
        try {
            //1.创建检索请求对象
            SearchRequest searchRequest = this.buildDSL(queryVo);
            System.err.println("本次检索DSL：");
            System.err.println(searchRequest.toString());
            //2.执行检索
            SearchResponse<AlbumInfoIndex> response = elasticsearchClient.search(searchRequest, AlbumInfoIndex.class);
            //3.解析ES响应数据
            return this.parseResult(response,queryVo);
        } catch (Exception e) {
            log.error("【搜索服务】检索专辑异常：{}", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public SearchRequest buildDSL(AlbumIndexQuery queryVo) {
       //1.创建检索请求构建器对象，指定检索索引库名称
    SearchRequest.Builder searchRequestBuilder = new SearchRequest.Builder();
    searchRequestBuilder.index(INDEX_NAME);

    //2.设置查询条件 请求体参数中"query" 包含：关键字，分类ID过滤，属性过滤
    BoolQuery.Builder allBoolQueryBuilder = new BoolQuery.Builder();
    //2.1 设置关键字查询 采用bool查询 满足：标题中包含或者介绍中包含或者等值主播名称 任意条件即可返回文档
    String keyword = queryVo.getKeyword();
    if (StringUtils.isNotBlank(keyword)) {
        //2.1.1 创建关键字查询bool查询对象 内部：三个条件满足其一即可
        BoolQuery.Builder keywordBoolQueryBuilder = new BoolQuery.Builder();
        keywordBoolQueryBuilder.should(s -> s.match(m -> m.field("albumTitle").query(keyword)));
        keywordBoolQueryBuilder.should(s -> s.match(m -> m.field("albumIntro").query(keyword)));
        keywordBoolQueryBuilder.should(s -> s.term(t -> t.field("announcerName").value(keyword)));
        //2.1.2 将关键字bool查询对象放入最大bool查询对象中
        allBoolQueryBuilder.must(keywordBoolQueryBuilder.build()._toQuery());
    }
    //2.2 设置1、2、3级分类过滤数据 使用Filter不会对文档进行算分，且会进行缓存命中数据
    if (queryVo.getCategory1Id() != null) {
        allBoolQueryBuilder.filter(f -> f.term(t -> t.field("category1Id").value(queryVo.getCategory1Id())));
    }
    if (queryVo.getCategory2Id() != null) {
        allBoolQueryBuilder.filter(f -> f.term(t -> t.field("category2Id").value(queryVo.getCategory2Id())));
    }
    if (queryVo.getCategory3Id() != null) {
        allBoolQueryBuilder.filter(f -> f.term(t -> t.field("category3Id").value(queryVo.getCategory3Id())));
    }
    //2.3 设置若干项属性及属性值过滤条件 每循环一次构建一个Nested查询对象 某个属性过滤条件形式 属性id:属性值id
    List<String> attributeList = queryVo.getAttributeList();
    if (CollectionUtil.isNotEmpty(attributeList)) {
        //属性id:属性值id
        for (String attribute : attributeList) {
            String[] split = attribute.split(":");
            if (split != null && split.length == 2) {
                String attrId = split[0];
                String attrValueId = split[1];
                //2.3.1 创建Nested嵌套查询对象
                NestedQuery nestedQuery = NestedQuery.of(
                        o->o.path("attributeValueIndexList")
                                .query(q->q.bool(
                                        b->b.must(
                                                m->m.term(t->t.field("attributeValueIndexList.attributeId").value(attrId))
                                        ).must(
                                                m->m.term(t->t.field("attributeValueIndexList.valueId").value(attrValueId))
                                        )
                                ))
                );
                allBoolQueryBuilder.filter(nestedQuery._toQuery());
            }
        }
    }

    searchRequestBuilder.query(allBoolQueryBuilder.build()._toQuery());

    //3.设置分页 设置请求参数中"from","size" 起始位置 页大小
    int from = (queryVo.getPageNo() - 1) * queryVo.getPageSize();
    searchRequestBuilder.from(from).size(queryVo.getPageSize());

    //4.设置关键字高亮 设置请求参数中"highlight" 包含：高亮字段、高亮标签
    if (StringUtils.isNotBlank(keyword)) {
        searchRequestBuilder.highlight(h -> h.fields("albumTitle", hf -> hf.preTags("<font style='color:red'>").postTags("</font>")));
    }

    //5.设置排序 设置请求参数中"sort" 包含：排序字段、排序方式
    if (StringUtils.isNotBlank(queryVo.getOrder())) {
        //5.1 先获取排序条件，根据冒号:进行字符串分割
        String[] split = queryVo.getOrder().split(":");
        if (split != null && split.length == 2) {
            String orderFile = "";
            //5.2 获取排序字段 跟 排序方式
            switch (split[0]) {
                case "1":
                    orderFile = "hotScore";
                    break;
                case "2":
                    orderFile = "playStatNum";
                    break;
                case "3":
                    orderFile = "createTime";
                    break;
            }
            String finalOrderFile = orderFile;
            searchRequestBuilder.sort(s -> s.field(fs -> fs.field(finalOrderFile).order("asc".equals(split[1]) ? SortOrder.Asc : SortOrder.Desc)));
        }
    }

    //6.设置检索及响应ES字段 设置请求参数中"_source" 包含需要响应的业务字段
    searchRequestBuilder.source(s -> s.filter(f -> f.excludes("attributeValueIndexList", "category3Id", "category2Id", "category1Id")));

    return searchRequestBuilder.build();
    }

   /**
 * 解析ES检索结果，封装自定义结果
 *
 * @param response ·
 * @param queryVo
 * @return
 */
@Override
public AlbumSearchResponseVo parseResult(SearchResponse<AlbumInfoIndex> response, AlbumIndexQuery queryVo) {
    AlbumSearchResponseVo vo = new AlbumSearchResponseVo();
    //1.封装分页信息
    long total = response.hits().total().value();
    Integer pageSize = queryVo.getPageSize();
    long totalPage = total % pageSize == 0 ? total / pageSize : total / pageSize + 1;
    vo.setTotal(total);
    vo.setPageSize(pageSize);
    vo.setTotalPages(totalPage);
    vo.setPageNo(queryVo.getPageNo());

    //2.封装业务数据
    List<Hit<AlbumInfoIndex>> hits = response.hits().hits();
    if (CollectionUtil.isNotEmpty(hits)) {
        List<AlbumInfoIndexVo> albumInfoIndexVoList = hits.stream().map(hit -> {
            //获取专辑对象
            AlbumInfoIndex albumInfoIndex = hit.source();
            //处理高亮
            Map<String, List<String>> highlightMap = hit.highlight();
            if (CollectionUtil.isNotEmpty(highlightMap)) {
                if (highlightMap.containsKey("albumTitle")) {
                    //获取高亮关键字
                    String albumTitle = highlightMap.get("albumTitle").get(0);
                    albumInfoIndex.setAlbumTitle(albumTitle);
                }
            }
            return BeanUtil.copyProperties(albumInfoIndex, AlbumInfoIndexVo.class);
        }).collect(Collectors.toList());

        vo.setList(albumInfoIndexVoList);
    }
    return vo;
}
}
