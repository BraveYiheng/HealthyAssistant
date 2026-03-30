package com.yiheng.healthyassistant.vo.chat;

import lombok.Data;

/**
 * 聊天消息条目
 * GET /v1/chat/history/{sessionId} 列表元素
 * POST /v1/chat/send 响应体（返回 AI 回复那一条）
 *
 * @author 梁毅恒
 */
@Data
public class ChatMessageVo {

    private Long   id;

    /** user / assistant（system 消息不下发给前端）*/
    private String role;

    private String content;

    /** 消息时间，格式 HH:mm（当天）/ MM-dd HH:mm（历史）*/
    private String time;
}
