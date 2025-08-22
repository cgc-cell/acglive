package com.acglive.api.provider;

import com.acglive.model.entity.Video;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.es.EsComponent;
import com.acglive.model.enums.SearchOrderTypeEnum;
import com.acglive.service.VideoService;

import javax.annotation.Resource;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@RestController
@RequestMapping("/inner/video")
public class VideoApi {

    @Resource
    private VideoService videoService;

    @Resource
    private EsComponent esComponent;

    @PostMapping("/selectById")
    public Video selectById(String videoId) {
        return videoService.getById(videoId);
    }

    @PostMapping("/updateCountInfo")
    public void updateCountInfo(String videoId, String field, Integer changeCount) {
        videoService.updateCountInfo(videoId, field, changeCount);
    }

    @PostMapping("/updateDocCount")
    public void updateDocCount(String videoId, SearchOrderTypeEnum searchOrderTypeEnum, Integer changeCount) {
        esComponent.updateDocCount(videoId, searchOrderTypeEnum.getField(), changeCount);
    }

    @PostMapping("/recommendVideo")
    Boolean recommendVideo(String videoId) {
        return videoService.recommendVideo(videoId);
    }

    @PostMapping("/deleteVideo")
    void deleteVideo(String videoId, String userId) {
        videoService.deleteVideo(videoId, userId);
    }

    @PostMapping("/count")
    public Long count(QueryWrapper<Video> videoQueryWrapper) {
        return videoService.count(videoQueryWrapper);
    }

    @PostMapping("/addPlayCount")
    void addPlayCount(@RequestParam String videoId) {
        videoService.addPlayCount(videoId);
    }
}
