package com.acglive.model.dto.message;

import lombok.Data;

/**
 * @author cgc
 * @date 2024/12/15
 * @description:
 */
@Data
public class MessageExtendDTO {

    private String messageContent;

    private String messageContentReply;

    /**
     * 审核状态
     */
    private Integer auditStatus;
}
