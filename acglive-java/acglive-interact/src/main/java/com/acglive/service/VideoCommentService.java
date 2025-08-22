package com.acglive.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.acglive.model.dto.comment.CommentLoadRequest;
import com.acglive.model.entity.VideoComment;
import com.acglive.model.query.VideoCommentQuery;
import com.acglive.model.vo.UserVO;
import com.acglive.model.vo.VideoCommentResultVO;

import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【videoComment(评论表)】的数据库操作Service
 * @createDate 2024-12-07 12:14:12
 */
public interface VideoCommentService extends IService<VideoComment> {

    VideoCommentResultVO loadComment(CommentLoadRequest commentLoadRequest, UserVO userVO);

    VideoComment addComment(VideoComment videoComment, Integer replyCommentId);

    List<VideoComment> listByParams(VideoCommentQuery query);

    Boolean topComment(Integer commentId, String userId);

    Boolean cancelTopComment(Integer commentId, String userId);

    Boolean deleteComment(Integer commentId, String userId);
}
