package com.atguigu.tingshu.account.api;

import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.login.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.vo.account.AccountLockResultVo;
import com.atguigu.tingshu.vo.account.AccountLockVo;
import io.swagger.v3.oas.annotations.Operation;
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

}

