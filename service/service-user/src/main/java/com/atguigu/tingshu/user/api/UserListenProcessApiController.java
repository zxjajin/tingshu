package com.atguigu.tingshu.user.api;

import com.atguigu.tingshu.common.login.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.user.service.UserListenProcessService;
import com.atguigu.tingshu.vo.user.UserLastListenVo;
import com.atguigu.tingshu.vo.user.UserListenProcessVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Tag(name = "用户声音播放进度管理接口")
@RestController
@RequestMapping("api/user")
@SuppressWarnings({"all"})
public class UserListenProcessApiController {

	@Autowired
	private UserListenProcessService userListenProcessService;

	/**
	 * 查询当前用户对于入参声音上次播放时间
	 *
	 * @param trackId
	 * @return
	 */
	@GuiguLogin //必须登录  true:每试听几秒引导用户登录； false:允许用户一直进行试听
	@GetMapping("/userListenProcess/getTrackBreakSecond/{trackId}")
	public Result<BigDecimal> getTrackBreakSecond(@PathVariable Long trackId) {
		Long userId = AuthContextHolder.getUserId();
		BigDecimal breakSec = userListenProcessService.getTrackBreakSecond(userId, trackId);
		return Result.ok(breakSec);
	}

	/**
	 * 新增或更新用户声音播放进度
	 * @param userListenProcessVo
	 * @return
	 */
	@Operation(summary = "新增或更新用户声音播放进度")
	@GuiguLogin
	@PostMapping("/userListenProcess/updateListenProcess")
	public Result updateListenProcess(@RequestBody UserListenProcessVo userListenProcessVo) {
		userListenProcessService.updateListenProcess(userListenProcessVo);
		return Result.ok();
	}

	/**
	 * 获取用户最近一次播放记录
	 * @return
	 */
	@Operation(summary = "获取用户最近一次播放记录")
	@GuiguLogin
	@GetMapping("/userListenProcess/getLatelyTrack")
	public Result<UserLastListenVo> getLatelyTrack(){
		Long userId = AuthContextHolder.getUserId();
		UserLastListenVo userLastListenVo = userListenProcessService.getLatelyTrack(userId);
		return Result.ok(userLastListenVo);
	}
}

