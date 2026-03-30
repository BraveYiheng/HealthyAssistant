package com.yiheng.healthyassistant.vo.chat;

import lombok.Data;

/**
 * 会话列表条目（GET /v1/chat/sessions 列表元素）
 * 对应前端 ChatView.vue sessions 数组元素
 *
 * @author 梁毅恒
 */
@Data
public class ChatSessionVo {

    private Long   sessionId;

    /** 取该会话第一条 user 消息前15字作为标题 */
    private String title;

    /** 最新消息时间，格式 yyyy-MM-dd HH:mm */
    private String latestTime;

    /** 消息总数（含 system 消息）*/
    private Integer messageCount;
}
