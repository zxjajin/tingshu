package com.atguigu.tingshu.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.atguigu.tingshu.common.constant.KafkaConstant;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.service.KafkaService;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.common.util.MongoUtil;
import com.atguigu.tingshu.model.user.UserListenProcess;
import com.atguigu.tingshu.user.service.UserListenProcessService;
import com.atguigu.tingshu.vo.album.TrackStatMqVo;
import com.atguigu.tingshu.vo.user.UserLastListenVo;
import com.atguigu.tingshu.vo.user.UserListenProcessVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@SuppressWarnings({"all"})
public class UserListenProcessServiceImpl implements UserListenProcessService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private KafkaService kafkaService;

    /**
     * 查询当前用户对于入参声音上次播放时间
     *
     * @param trackId
     * @return
     */
    @Override
    public BigDecimal getTrackBreakSecond(Long userId, Long trackId) {
        //1.封装查询条件：用户ID+声音ID
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId).and("trackId").is(trackId));
        //2.动态获取当前用户集合名称
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.USER_LISTEN_PROCESS, userId);
        //3.执行查询MongoDB中存入用户声音播放进度
        UserListenProcess userListenProcess = mongoTemplate.findOne(query, UserListenProcess.class, collectionName);
        if (userListenProcess != null) {
            return userListenProcess.getBreakSecond();
        }
        return new BigDecimal("0.00");
    }

    /**
     * 新增或更新用户声音播放进度
     *
     * @param vo
     * @return
     */
    @Override
    public void updateListenProcess(UserListenProcessVo vo) {
        Long userId = AuthContextHolder.getUserId();
        //1.根据用户ID+声音ID查询播放进度
        Query query = new Query(Criteria.where("userId").is(userId).and("trackId").is(vo.getTrackId()));
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.USER_LISTEN_PROCESS, userId);
        UserListenProcess listenProcess = mongoTemplate.findOne(query, UserListenProcess.class, collectionName);
        if (listenProcess != null) {
            //2.如果播放进度存在，直接修改播放进度：秒数
            listenProcess.setUpdateTime(new Date());
            listenProcess.setBreakSecond(vo.getBreakSecond());
            mongoTemplate.save(listenProcess, collectionName);
        } else {
            //3.如果播放进度不存在，新增播放进度文档到MOngoDB
            listenProcess = new UserListenProcess();
            BeanUtil.copyProperties(vo, listenProcess);
            listenProcess.setUserId(userId);
            listenProcess.setIsShow(1);
            listenProcess.setCreateTime(new Date());
            listenProcess.setUpdateTime(new Date());
            mongoTemplate.save(listenProcess, collectionName);
        }

        //4.TODO 基于Kafka消息队列异步更新声音/专辑统计信息
        //4.1 避免用户“恶意”刷播放量，业务要求：一天内同一个用户对同一个声音统计信息只能更新一次
        String key = RedisConstant.USER_TRACK_REPEAT_STAT_PREFIX + userId + ":" + vo.getTrackId();
        Boolean flag = redisTemplate.opsForValue().setIfAbsent(key, userId, 24, TimeUnit.HOURS);
        //4.2 封装更新统计信息MQ对象，将发送到“声音统计话题”，将来由专辑微服务（消费者）监听更新声音，专辑统计信息
        if (flag) {
            TrackStatMqVo mqVo = new TrackStatMqVo();
            //为了避免MQ服务器对同一个消息进行多次投递，产生业务标识
            mqVo.setBusinessNo(RedisConstant.BUSINESS_PREFIX + IdUtil.fastSimpleUUID());
            mqVo.setStatType(SystemConstant.TRACK_STAT_PLAY);
            mqVo.setAlbumId(vo.getAlbumId());
            mqVo.setTrackId(vo.getTrackId());
            mqVo.setCount(1);
            kafkaService.sendMessage(KafkaConstant.QUEUE_TRACK_STAT_UPDATE, JSON.toJSONString(mqVo));
        }
    }

    /**
     * 获取用户最近一次播放记录
     *
     * @return
     */
    @Override
    public UserLastListenVo getLatelyTrack(Long userId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId));
        query.with(Sort.by(Sort.Order.desc("updateTime")));
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.USER_LISTEN_PROCESS, userId);
        UserLastListenVo lastListenVo = mongoTemplate.findOne(query, UserLastListenVo.class, collectionName);
        return lastListenVo;
    }
}
