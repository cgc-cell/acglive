package com.acglive.api.provider;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.model.entity.VideoFile;
import com.acglive.service.VideoFileService;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@RestController
@RequestMapping("/inner/videoFile")
public class VideoFileApi {

    @Resource
    private VideoFileService videoFileService;

    @PostMapping("/getVideoFileById")
    public VideoFile getVideoById(@NotEmpty String videoFileId) {
        return videoFileService.getById(videoFileId);
    }
}
