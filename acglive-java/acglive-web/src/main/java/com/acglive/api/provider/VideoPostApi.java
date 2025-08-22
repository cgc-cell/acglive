package com.acglive.api.provider;

import org.springframework.web.bind.annotation.*;
import com.acglive.model.dto.videoPost.VideoPostQueryRequest;
import com.acglive.model.entity.VideoFilePost;
import com.acglive.model.entity.VideoPost;
import com.acglive.model.vo.VideoPostVO;
import com.acglive.service.VideoPostService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@RestController
@RequestMapping("/inner/videoPost")
public class VideoPostApi {

    @Resource
    private VideoPostService videoPostService;

    @PostMapping("/transferVideoFile")
    public void transferVideoFile(@RequestBody VideoFilePost videoFilePost) {
        videoPostService.transferVideoFile(videoFilePost);
    }

    @PostMapping("/selectById")
    public VideoPost selectById(String videoId) {
        return videoPostService.getById(videoId);
    }

    @PostMapping("/loadVideoPost")
    List<VideoPostVO> loadVideoPost(@RequestBody VideoPostQueryRequest videoPostQueryRequest) {
        String userId = videoPostQueryRequest.getUserId();
        return videoPostService.loadVideoPost(videoPostQueryRequest, userId);
    }

    @PostMapping("/auditVideo")
    void auditVideo(String videoId, Integer status, String reason) {
        videoPostService.auditVideo(videoId, status, reason);
    }
}
