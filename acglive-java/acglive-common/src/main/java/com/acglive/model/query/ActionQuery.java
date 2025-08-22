package com.acglive.model.query;

import lombok.Data;
import com.acglive.common.PageRequest;

import javax.validation.constraints.NotEmpty;

/**
 * @author cgc
 * @date 2024/12/11
 * @description:
 */
@Data
public class ActionQuery extends PageRequest {

    /**
     * 用户 id
     */
    @NotEmpty
    private String userId;

    private Boolean queryVideo;

    private Integer actionType;
}
