package com.acglive.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import com.acglive.annotation.AuthCheck;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.config.SystemSetting;
import com.acglive.redis.RedisComponent;

import javax.annotation.Resource;

/**
 * @author cgc
 * @date 2024/12/22
 * @description: 系统设置接口
 */
@Api(tags = "系统设置接口")
@RestController
@RequestMapping("/system")
public class SystemController {

    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "获取系统设置")
    @AuthCheck
    @GetMapping("/getSystemSetting")
    public BaseResponse<SystemSetting> getSystemSetting() {
        SystemSetting systemSetting = redisComponent.getSystemSetting();
        return ResultUtils.success(systemSetting);
    }

    @ApiOperation(value = "保存系统设置")
    @AuthCheck
    @PostMapping("/saveSystemSetting")
    public BaseResponse<String> saveSystemSetting(@RequestBody SystemSetting systemSetting) {
        redisComponent.saveSystemSetting(systemSetting);
        return ResultUtils.success("保存成功");
    }
}
