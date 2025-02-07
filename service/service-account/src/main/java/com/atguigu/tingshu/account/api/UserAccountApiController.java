package com.atguigu.tingshu.account.api;

import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.login.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.account.UserAccountDetail;
import com.atguigu.tingshu.vo.account.AccountLockResultVo;
import com.atguigu.tingshu.vo.account.AccountLockVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Tag(name = "用户账户管理")
@RestController
@RequestMapping("api/account")
@SuppressWarnings({"all"})
public class UserAccountApiController {

	@Autowired
	private UserAccountService userAccountService;


	/**
	 * 获取当前登录用户账户：可用余额
	 *
	 * @return
	 */
	@GuiguLogin
	@GetMapping("/userAccount/getAvailableAmount")
	public Result<BigDecimal> getAvailableAmount() {
		Long userId = AuthContextHolder.getUserId();
		BigDecimal availableAmount = userAccountService.getAvailableAmount(userId);
		return Result.ok(availableAmount);
	}

	/**
	 * 检查及锁定账户金额:验证账户余额是否充足、将部分金额进行锁定
	 *
	 * @param accountLockVo
	 * @return
	 */
	@Operation(summary = "检查及锁定账户金额")
	@GuiguLogin
	@PostMapping("/userAccount/checkAndLock")
	public Result<AccountLockResultVo> checkAndLock(@RequestBody AccountLockVo accountLockVo) {
		Long userId = AuthContextHolder.getUserId();
		AccountLockResultVo accountLockResultVo = userAccountService.checkAndLock(accountLockVo, userId);
		return Result.ok(accountLockResultVo);
	}

	/**
	 * 用户充值记录
	 * @param page
	 * @param limit
	 * @return
	 */
	@GuiguLogin
	@Operation(summary = "获取用户充值记录")
	@GetMapping("/userAccount/findUserRechargePage/{page}/{limit}")
	public Result findUserRechargePage(
			@Parameter(name = "page", description = "当前页码", required = true)
			@PathVariable Long page,

			@Parameter(name = "limit", description = "每页记录数", required = true)
			@PathVariable Long limit) {
		// 获取到用户Id
		Long userId = AuthContextHolder.getUserId();
		// 构建Page对象
		Page<UserAccountDetail> pageParam = new Page<>(page, limit);
		// 调用服务层方法
		IPage<UserAccountDetail> pageModel = userAccountService.getUserRechargePage(pageParam, userId);
		// 返回数据
		return Result.ok(pageModel);
	}

	@GuiguLogin
	@Operation(summary = "获取用户消费记录")
	@GetMapping("/userAccount/findUserConsumePage/{page}/{limit}")
	public Result getUserConsumePage(
			@Parameter(name = "page", description = "当前页码", required = true)
			@PathVariable Long page,

			@Parameter(name = "limit", description = "每页记录数", required = true)
			@PathVariable Long limit) {
		// 获取到用户Id
		Long userId = AuthContextHolder.getUserId();
		Page<UserAccountDetail> pageParam = new Page<>(page, limit);
		IPage<UserAccountDetail> pageModel = userAccountService.getUserConsumePage(pageParam, userId);
		return Result.ok(pageModel);
	}
}

