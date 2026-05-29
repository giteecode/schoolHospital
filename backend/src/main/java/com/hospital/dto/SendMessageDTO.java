package com.hospital.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 发送消息DTO
 */
@Data
public class SendMessageDTO {

    /**
     * 会话ID
     */
    @NotNull(message = "会话ID不能为空")
    private Long conversationId;

    /**
     * 消息类型：1-文字，2-图片
     */
    @NotNull(message = "消息类型不能为空")
    private Integer messageType;

    /**
     * 消息内容
     */
    @NotNull(message = "消息内容不能为空")
    private String content;
}
