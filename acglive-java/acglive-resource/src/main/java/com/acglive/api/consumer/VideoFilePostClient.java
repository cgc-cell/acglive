package com.acglive.api.consumer;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.acglive.model.entity.VideoFilePost;

/**
 * @author cgc
 * @date 2025/3/28
 * @description:
 */
@FeignClient(name = "acglive-web", contextId = "videoFilePostClient")
public interface VideoFilePostClient {
    @PostMapping("/inner/videoFilePost/getVideoFilePostById")
    VideoFilePost getVideoFileById(@RequestParam String videoFileId);
}
