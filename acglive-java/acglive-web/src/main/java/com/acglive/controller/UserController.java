package com.acglive.controller;

import cn.hutool.core.util.StrUtil;
import com.wf.captcha.ArithmeticCaptcha;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import com.acglive.common.BaseResponse;
import com.acglive.common.HttpStatusCode;
import com.acglive.common.ResultUtils;
import com.acglive.constant.RedisConstant;
import com.acglive.exception.BusinessException;
import com.acglive.exception.ThrowUtils;
import com.acglive.model.dto.user.UserLoginRequest;
import com.acglive.model.dto.user.UserRegisterRequest;
import com.acglive.model.vo.CheckCodeVO;
import com.acglive.model.vo.UserVO;
import com.acglive.redis.RedisComponent;
import com.acglive.service.UserService;
import com.acglive.utils.NetUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 用户接口
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "用户接口")
public class UserController {
    @Resource
    private UserService userService;

    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "获取验证码")
    @GetMapping("/checkCode")
    public BaseResponse<CheckCodeVO> checkCode() {
        ArithmeticCaptcha captcha = new ArithmeticCaptcha(100, 42);
        String code = captcha.text();
        String checkCodeKey = redisComponent.saveCheckCode(code);
        String checkCodeBase64 = captcha.toBase64();
        CheckCodeVO checkCodeVO = new CheckCodeVO();
        checkCodeVO.setCheckCode(checkCodeBase64);
        checkCodeVO.setCheckCodeKey(checkCodeKey);

        return ResultUtils.success(checkCodeVO);
    }

    @ApiOperation(value = "注册")
    @PostMapping("/register")
    public BaseResponse<Boolean> register(@RequestBody UserRegisterRequest userRegisterRequest) {
        try {
            ThrowUtils.throwIf(userRegisterRequest == null, HttpStatusCode.PARAMS_ERROR);
            if (!userRegisterRequest.getCheckCode().equalsIgnoreCase(redisComponent.getCheckCode(userRegisterRequest.getCheckCodeKey()))) {
                throw new BusinessException(HttpStatusCode.PARAMS_ERROR, "验证码错误");
            }
            Boolean register = userService.register(userRegisterRequest);
            return ResultUtils.success(register);
        } finally {
            redisComponent.cleanCheckCode(userRegisterRequest.getCheckCodeKey());
        }
    }

    @ApiOperation(value = "登录")
    @PostMapping("/login")
    public BaseResponse<UserVO> login(@RequestBody UserLoginRequest userLoginRequest) {
        ThrowUtils.throwIf(userLoginRequest == null, HttpStatusCode.PARAMS_ERROR);
        String ip = NetUtil.getIpAddress();
        UserVO userVO = userService.login(userLoginRequest, ip);
        return ResultUtils.success(userVO);
    }

    @ApiOperation(value = "自动登录")
    @GetMapping("/autoLogin")
    public BaseResponse<UserVO> autoLogin(HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        if (userVO == null) {
            return ResultUtils.success(null);
        }
        if (userVO.getExpireAt() - System.currentTimeMillis() < RedisConstant.TIME_1DAY) {
            redisComponent.saveUserVO(userVO);
        }
        return ResultUtils.success(userVO);
    }

    @ApiOperation(value = "退出登录")
    @GetMapping("/logout")
    public BaseResponse<String> logout(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (StrUtil.isBlank(token)) {
            return ResultUtils.success(null);
        }
        redisComponent.cleanToken(token);
        return ResultUtils.success("退出登录成功");
    }
}
