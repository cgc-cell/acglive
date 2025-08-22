package com.acglive.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.annotation.AuthCheck;
import com.acglive.annotation.RecordMessage;
import com.acglive.api.consumer.WebClient;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.constant.UserConstant;
import com.acglive.model.dto.videoPost.VideoPostAuditRequest;
import com.acglive.model.dto.videoPost.VideoPostQueryRequest;
import com.acglive.model.entity.VideoFilePost;
import com.acglive.model.enums.MessageTypeEnum;
import com.acglive.model.vo.UserVO;
import com.acglive.model.vo.VideoPostVO;
import com.acglive.redis.RedisComponent;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/22
 * @description: 视频接口
 */
@Slf4j
@Api(tags = "视频接口")
@RestController
@RequestMapping("/video")
public class VideoController {

    @Resource
    private WebClient webClient;

    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "查询稿件接口")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/loadVideoPost")
    public BaseResponse<Page<VideoPostVO>> loadVideoPost(@RequestBody VideoPostQueryRequest videoPostQueryRequest,
                                                         HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        videoPostQueryRequest.setUserId(userVO.getId());
        List<VideoPostVO> record = webClient.loadVideoPost(videoPostQueryRequest);
        Page<VideoPostVO> res = new Page<>();
        res.setRecords(record);
        res.setCurrent(videoPostQueryRequest.getCurrent());
        res.setSize(videoPostQueryRequest.getPageSize());
        res.setSize(record.size());
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "视频审核接口")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @RecordMessage(messageType = MessageTypeEnum.SYSTEM)
    @PostMapping("/auditVideoPost")
    public BaseResponse<String> auditVideoPost(@RequestBody VideoPostAuditRequest videoPostAuditRequest) {
        String videoId = videoPostAuditRequest.getVideoId();
        Integer status = videoPostAuditRequest.getStatus();
        String reason = videoPostAuditRequest.getReason();
        webClient.auditVideo(videoId, status, reason);
        return ResultUtils.success(videoId+"视频审核成功");
//        return ResultUtils.error(ErrorCode.PARAMS_ERROR,"error");
    }

    @ApiOperation(value = "设置推荐视频接口")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/recommendVideo")
    public BaseResponse<Boolean> recommendVideo(@NotEmpty String videoId) {
        Boolean res = webClient.recommendVideo(videoId);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "删除视频接口")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/deleteVideo")
    public BaseResponse<String> deleteVideo(@NotEmpty String videoId) {
        webClient.deleteVideo(videoId, null);
        return ResultUtils.success(videoId+"视频删除成功");
    }

    @ApiOperation(value = "查询视频分 p 接口")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/loadVideoPList")
    public BaseResponse<List<VideoFilePost>> loadVideoPList(@NotEmpty String videoId) {
        List<VideoFilePost> videoFilePostList = webClient.selectVideoFileList(videoId);
        return ResultUtils.success(videoFilePostList);
    }
}
