package com.acglive.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.annotation.AuthCheck;
import com.acglive.api.consumer.WebClient;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.constant.UserConstant;
import com.acglive.model.dto.user.UserChangeStatusRequest;
import com.acglive.model.dto.user.UserLoadRequest;
import com.acglive.model.entity.User;

import javax.annotation.Resource;

/**
 * @author cgc
 * @date 2024/12/22
 * @description: 用户管理接口
 */
@Api(tags = "用户管理接口")
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private WebClient webClient;

    @ApiOperation(value = "查询用户")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/loadUser")
    public BaseResponse<Page<User>> loadUser(@RequestBody UserLoadRequest userLoadRequest) {
        Page<User> page = webClient.page(userLoadRequest);
        return ResultUtils.success(page);
    }

    @ApiOperation(value = "修改用户状态")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/changeStatus")
    public BaseResponse<Boolean> changeStatus(@RequestBody UserChangeStatusRequest userChangeStatusRequest) {
        Boolean res = webClient.changeStatus(userChangeStatusRequest);
        return ResultUtils.success(res);
    }
}
