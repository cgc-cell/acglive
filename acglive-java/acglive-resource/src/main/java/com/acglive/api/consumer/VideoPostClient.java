package com.acglive.api.consumer;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.acglive.model.entity.VideoFilePost;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@FeignClient(name = "acglive-web")
public interface VideoPostClient {

    @PostMapping("/inner/videoPost/transferVideoFile")
    void transferVideoFile(@RequestBody VideoFilePost videoFilePost);
}
