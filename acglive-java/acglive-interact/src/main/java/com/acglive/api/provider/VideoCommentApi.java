package com.acglive.api.provider;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.web.bind.annotation.*;
import com.acglive.model.entity.VideoComment;
import com.acglive.model.query.VideoCommentQuery;
import com.acglive.service.VideoCommentService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/22
 * @description:
 */
@RestController
@RequestMapping("/inner/videoComment")
public class VideoCommentApi {

    @Resource
    private VideoCommentService videoCommentService;

    @PostMapping("/listByParams")
    List<VideoComment> listByParams(@RequestBody VideoCommentQuery videoCommentQuery) {
        return videoCommentService.listByParams(videoCommentQuery);
    }

    @PostMapping("deleteComment")
    Boolean deleteComment(Integer commentId, String userId) {
        return videoCommentService.deleteComment(commentId, null);
    }

    @PostMapping("/deleteVideoComment")
    void deleteVideoComment(@RequestParam String videoId) {
        QueryWrapper<VideoComment> videoCommentQueryWrapper = new QueryWrapper<>();
        videoCommentQueryWrapper.eq("videoId", videoId);
        videoCommentService.remove(videoCommentQueryWrapper);
    }
}
