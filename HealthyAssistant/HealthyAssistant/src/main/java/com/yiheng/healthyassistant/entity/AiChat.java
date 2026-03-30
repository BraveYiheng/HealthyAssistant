package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 对话消息表 (T8)
 * 对应模块：【智能问答】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, session_id, role, content, created_at
 *  一条记录代表一条消息，可区分 user / assistant / system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_chat")
public class AiChat implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 会话ID（同一轮对话共享）（session_id） */
    private Long sessionId;

    /** 消息角色：user / assistant / system（role） */
    private String role;

    /** 消息内容（content） */
    private String content;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

