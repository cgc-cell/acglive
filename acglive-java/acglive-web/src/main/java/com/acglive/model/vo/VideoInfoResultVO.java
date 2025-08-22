package com.acglive.model.vo;

import com.acglive.model.entity.Video;
import lombok.Data;
import com.acglive.model.entity.Action;

import java.io.Serializable;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/6
 * @description: 视频详情 VO
 */
@Data
public class VideoInfoResultVO implements Serializable {

    private static final long serialVersionUID = -6559627645429069138L;
    private Video video;
    private List<Action> userActionList;
}
