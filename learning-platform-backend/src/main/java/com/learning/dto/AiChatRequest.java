package com.learning.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * AI对话请求 DTO
 */
public class AiChatRequest {

    /** 对话ID（可选，不传则创建新对话） */
    private Long conversationId;

    /** 用户消息内容 */
    @NotBlank(message = "消息内容不能为空")
    private String message;

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
