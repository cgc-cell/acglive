package com.acglive.model.query;

import lombok.Data;
import com.acglive.common.PageRequest;

/**
 * @author cgc
 * @date 2024/12/11
 * @description:
 */
@Data
public class SeriesContentQuery extends PageRequest {

    private Boolean queryVideo;

    private Integer seriesId;
}
