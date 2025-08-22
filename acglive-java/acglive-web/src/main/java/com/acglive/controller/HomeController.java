package com.acglive.controller;

import cn.hutool.core.bean.BeanUtil;
import com.acglive.model.entity.Video;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import com.acglive.annotation.AuthCheck;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.constant.UserConstant;
import com.acglive.mapper.FocusMapper;
import com.acglive.model.dto.home.HomeLoadVideoRequest;
import com.acglive.model.dto.user.UserUpdateRequest;
import com.acglive.model.entity.User;
import com.acglive.model.enums.VideoOrderTypeEnum;
import com.acglive.model.query.FocusQuery;
import com.acglive.model.vo.FocusVO;
import com.acglive.model.vo.UserVO;
import com.acglive.redis.RedisComponent;
import com.acglive.service.FocusService;
import com.acglive.service.UserService;
import com.acglive.service.VideoService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 个人中心接口
 */
@Api(tags = "个人中心接口")
@RestController
@RequestMapping("/home")
public class HomeController {
    @Resource
    private UserService userService;

    @Resource
    private VideoService videoService;

    @Resource
    private FocusService focusService;

    @Resource
    private FocusMapper focusMapper;

    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "获取个人账号信息")
    @GetMapping("/getUserInfo")
    public BaseResponse<UserVO> getUserInfo(@NotEmpty String userId, HttpServletRequest request) {
        String token = request.getHeader("token");
        String currentUserId = null;
        if (token != null) {
            UserVO userVO = redisComponent.getUserVO(token);
            currentUserId = userVO.getId();
        }
        UserVO userDetailInfo = userService.getUserDetailInfo(currentUserId, userId);
        return ResultUtils.success(userDetailInfo);
    }

    @ApiOperation(value = "更新个人信息")
    @AuthCheck
    @PostMapping("/updateUserInfo")
    public BaseResponse<Boolean> updateUserInfo(@RequestBody UserUpdateRequest userUpdateRequest, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        User user = userService.getById(userVO.getId());
        BeanUtil.copyProperties(userUpdateRequest, user);
        boolean res = userService.updateUserInfo(user, userVO);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "更新主题")
    @AuthCheck
    @PostMapping("/updateTheme")
    public BaseResponse<Boolean> updateTheme(@Min(1) @Max(10) Integer theme, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        User user = userService.getById(userVO.getId());
        user.setTheme(theme);
        boolean res = userService.updateById(user);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "关注")
    @AuthCheck
    @PostMapping("/focus")
    public BaseResponse<Boolean> focusUser(@NotEmpty String focusUserId, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        boolean res = focusService.focusUser(userVO.getId(), focusUserId);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "取消关注")
    @AuthCheck
    @PostMapping("/cancelFocus")
    public BaseResponse<Boolean> cancelFocusUser(@NotEmpty String focusUserId, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        boolean res = focusService.cancelFocusUser(userVO.getId(), focusUserId);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "加载关注列表")
    @AuthCheck
    @GetMapping("/loadFocusList")
    public BaseResponse<Page<FocusVO>> loadFocusList(Integer pageNo, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        FocusQuery focusQuery = new FocusQuery();
        focusQuery.setUserId(userVO.getId());
        focusQuery.setPageNo(pageNo);
        focusQuery.setPageSize(10);
        focusQuery.setQueryType(UserConstant.ZERO);
        focusQuery.setOrderBy("focusTime desc");
        List<FocusVO> list = focusMapper.selectListByQuery(focusQuery);
        Page<FocusVO> page = new Page<>();
        page.setRecords(list);
        page.setTotal(list.size());
        page.setCurrent(pageNo);
        page.setSize(10);
        return ResultUtils.success(page);
    }

    @ApiOperation(value = "加载粉丝列表")
    @AuthCheck
    @GetMapping("/loadFansList")
    public BaseResponse<Page<FocusVO>> loadFansList(Integer pageNo, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        FocusQuery focusQuery = new FocusQuery();
        focusQuery.setFocusUserId(userVO.getId());
        focusQuery.setPageNo(pageNo);
        focusQuery.setPageSize(10);
        focusQuery.setQueryType(UserConstant.ONE);
        focusQuery.setOrderBy("focusTime desc");
        List<FocusVO> list = focusMapper.selectListByQuery(focusQuery);
        Page<FocusVO> page = new Page<>();
        page.setRecords(list);
        page.setTotal(list.size());
        page.setCurrent(pageNo);
        page.setSize(10);
        return ResultUtils.success(page);
    }

    @ApiOperation(value = "获取主页视频列表")
    @PostMapping("/loadVideoList")
    public BaseResponse<Page<Video>> loadVideoList(@RequestBody HomeLoadVideoRequest homeLoadVideoRequest, HttpServletRequest request) {
        QueryWrapper<Video> queryWrapper = new QueryWrapper<>();
        long current = homeLoadVideoRequest.getCurrent();
        long pageSize = homeLoadVideoRequest.getPageSize();
        Integer type = homeLoadVideoRequest.getType();
        if (type != null) {
            pageSize = 10;
        }
        VideoOrderTypeEnum orderTypeEnum = VideoOrderTypeEnum.getEnumByValue(homeLoadVideoRequest.getOrderType());
        if (orderTypeEnum == null) {
            orderTypeEnum = VideoOrderTypeEnum.CREATE_TIME;
        }
        queryWrapper.orderByDesc(orderTypeEnum.getField());
        String videoName = homeLoadVideoRequest.getVideoName();
        queryWrapper.like(!videoName.isEmpty(), "name", videoName);
        Page<Video> page = videoService.page(new Page<>(current, pageSize), queryWrapper);
        return ResultUtils.success(page);
    }
}
