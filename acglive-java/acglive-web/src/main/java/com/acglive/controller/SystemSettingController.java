package com.acglive.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.config.SystemSetting;
import com.acglive.redis.RedisComponent;

import javax.annotation.Resource;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 系统设置接口
 */
@Api(tags = "系统设置接口")
@RestController
@RequestMapping("/systemSetting")
public class SystemSettingController {
    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "获取系统设置")
    @GetMapping("/getSystemSetting")
    public BaseResponse<SystemSetting> getSystemSetting() {
        SystemSetting systemSetting = redisComponent.getSystemSetting();
        return ResultUtils.success(systemSetting);
    }
}
