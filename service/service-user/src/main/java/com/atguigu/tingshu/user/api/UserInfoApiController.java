package com.atguigu.tingshu.user.api;

import com.atguigu.tingshu.common.login.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.user.service.UserInfoService;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户管理接口")
@RestController
@RequestMapping("api/user")
@SuppressWarnings({"all"})
public class UserInfoApiController {

	@Autowired
	private UserInfoService userInfoService;

	/**
	 * 获取当前用户信息
	 * @return
	 */
	@Operation(summary = "获取当前用户信息")
	@GuiguLogin(required = true)
	@GetMapping("/wxLogin/getUserInfo")
	public Result<UserInfoVo> getUserInfo() {
		Long userId = AuthContextHolder.getUserId();
		UserInfoVo userInfo = userInfoService.getUserInfo(userId);
		return Result.ok(userInfo);
	}

}

