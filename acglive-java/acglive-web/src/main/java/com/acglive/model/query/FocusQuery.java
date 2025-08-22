package com.acglive.model.query;

import lombok.Data;
import com.acglive.model.entity.Focus;

/**
 * @author cgc
 * @date 2024/12/10
 * @description:
 */
@Data
public class FocusQuery extends Focus {
    private Integer queryType;

    private Integer pageNo;

    private Integer pageSize;

    private String orderBy;
}
