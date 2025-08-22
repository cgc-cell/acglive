package com.acglive.model.dto.videoPlayHistory;

import lombok.Data;
import com.acglive.common.PageRequest;

import java.io.Serializable;

/**
 * @author cgc
 * @date 2024/12/16
 * @description:
 */
@Data
public class VideoHistoryQueryRequest extends PageRequest implements Serializable {

    private String userId;

    private Boolean queryVideoInfo;
}
