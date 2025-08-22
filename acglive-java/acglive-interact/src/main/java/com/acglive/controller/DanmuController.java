package com.acglive.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.annotation.AuthCheck;
import com.acglive.api.consumer.VideoClient;
import com.acglive.common.BaseResponse;
import com.acglive.common.HttpStatusCode;
import com.acglive.common.ResultUtils;
import com.acglive.constant.UserConstant;
import com.acglive.exception.ThrowUtils;
import com.acglive.model.dto.danmu.DanmuLoadRequest;
import com.acglive.model.dto.danmu.DanmuPostRequest;
import com.acglive.model.entity.Danmu;
import com.acglive.model.entity.Video;
import com.acglive.model.query.DanmuQuery;
import com.acglive.model.vo.UserVO;
import com.acglive.redis.RedisComponent;
import com.acglive.service.DanmuService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 弹幕接口
 */
@Api(tags = "弹幕接口")
@RestController
@RequestMapping("/danmu")
public class DanmuController {
    @Resource
    private DanmuService danmuService;

    @Resource
    private VideoClient videoClient;

    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "发弹幕")
    @AuthCheck
    @PostMapping("/postDanmu")
    public BaseResponse<String> postDanmu(@RequestBody DanmuPostRequest danmuPostRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(danmuPostRequest == null, HttpStatusCode.PARAMS_ERROR);
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        Danmu danmu = new Danmu();
        BeanUtil.copyProperties(danmuPostRequest, danmu);
        danmu.setUserId(userVO.getId());
        danmu.setPostTime(DateUtil.date());
        danmuService.saveDanmu(danmu);

        return ResultUtils.success("弹幕发送成功");
    }

    @ApiOperation(value = "加载弹幕")
    @PostMapping("/loadDanmu")
    public BaseResponse<List<Danmu>> loadDanmu(@RequestBody DanmuLoadRequest danmuLoadRequest) {
        Video video = videoClient.selectById(danmuLoadRequest.getVideoId());
        if (video.getInteraction() != null && video.getInteraction().contains(UserConstant.ONE.toString())) {
            return ResultUtils.success(new ArrayList<>());
        }
        DanmuQuery danmuQuery = new DanmuQuery();
        BeanUtil.copyProperties(danmuLoadRequest, danmuQuery);
        danmuQuery.setQueryVideoInfo(true);
        List<Danmu> list = danmuService.selectListByParam(danmuQuery);
        return ResultUtils.success(list);
    }

    @ApiOperation(value = "加载所有弹幕")
    @AuthCheck
    @PostMapping("/loadAllDanmu")
    public BaseResponse<Page<Danmu>> loadDanmu(@RequestBody DanmuQuery danmuQuery, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        danmuQuery.setUserId(userVO.getId());
        danmuQuery.setQueryVideoInfo(true);
        Page<Danmu> page = new Page<>();
        List<Danmu> danmuList = danmuService.selectListByParam(danmuQuery);
        page.setRecords(danmuList);
        page.setTotal(danmuList.size());
        page.setCurrent(danmuQuery.getCurrent());
        page.setSize(danmuQuery.getPageSize());
        return ResultUtils.success(page);
    }

    @ApiOperation(value = "删除弹幕")
    @AuthCheck
    @PostMapping("/deleteDanmu")
    public BaseResponse<Boolean> deleteDanmu(@NotNull Integer danmuId, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        boolean res = danmuService.deleteDanmu(userVO.getId(), danmuId);
        return ResultUtils.success(res);
    }
}
