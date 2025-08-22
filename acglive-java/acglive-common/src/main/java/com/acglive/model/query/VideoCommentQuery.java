package com.acglive.model.query;

import lombok.Data;
import com.acglive.common.PageRequest;

/**
 * @author cgc
 * @date 2024/12/7
 * @description:
 */
@Data
public class VideoCommentQuery extends PageRequest {

    private String videoId;

    private String videoNameFuzzy;

    private String userId;

    private Integer parentCommentId;

    private Integer topType;

    private Boolean loadChildren;

    private Boolean queryVideoInfo;
}
