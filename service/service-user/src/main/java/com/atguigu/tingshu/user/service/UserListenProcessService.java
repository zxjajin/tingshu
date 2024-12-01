package com.atguigu.tingshu.user.service;

import com.atguigu.tingshu.vo.user.UserLastListenVo;
import com.atguigu.tingshu.vo.user.UserListenProcessVo;

import java.math.BigDecimal;

public interface UserListenProcessService {

    /**
     * 查询当前用户对于入参声音上次播放时间
     *
     * @param trackId
     * @return
     */
    BigDecimal getTrackBreakSecond(Long userId, Long trackId);

    /**
     * 新增或更新用户声音播放进度
     * @param userListenProcessVo
     * @return
     */
    void updateListenProcess(UserListenProcessVo userListenProcessVo);
    /**
     * 获取用户最近一次播放记录
     * @return
     */
    UserLastListenVo getLatelyTrack(Long userId);
}
