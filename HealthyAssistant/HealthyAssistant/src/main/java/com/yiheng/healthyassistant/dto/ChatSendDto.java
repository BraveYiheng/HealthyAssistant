package com.yiheng.healthyassistant.dto;

import lombok.Data;

/**
 * 发送 AI 聊天消息请求体
 * 对应前端 ChatView.vue sendMessage()
 *
 * @author 梁毅恒
 */
@Data
public class ChatSendDto {

    /**
     * 会话 ID（必填）
     * 从 /v1/chat/sessions 或新建会话接口获取
     */
    private Long sessionId;

    /** 用户消息内容 */
    private String content;
}
