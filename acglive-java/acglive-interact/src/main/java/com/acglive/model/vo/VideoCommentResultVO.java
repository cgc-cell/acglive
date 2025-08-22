package com.acglive.model.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import com.acglive.model.entity.Action;
import com.acglive.model.entity.VideoComment;

import java.io.Serializable;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/7
 * @description:
 */
@Data
public class VideoCommentResultVO implements Serializable {

    private static final long serialVersionUID = 8679828211028458315L;
    private Page<VideoComment> page;
    private List<Action> actionList;
}
