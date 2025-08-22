package com.acglive.api.consumer;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.acglive.model.entity.VideoPost;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@FeignClient(name = "acglive-web", contextId = "videoPostClient")
public interface VideoPostClient {

    @PostMapping("/inner/videoPost/selectById")
    VideoPost selectById(@RequestParam String videoId);
}
