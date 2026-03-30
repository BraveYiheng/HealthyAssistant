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
 * 系统日志表 (T10)
 * 对应模块：【数据监控】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, log_type, content, ip, uri, cost_ms, status, created_at
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_log")
public class SysLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（可为空）（user_id） */
    private Long userId;

    /** 日志类型：login_fail / api_call / operation（log_type） */
    private String logType;

    /** 日志内容描述（content） */
    private String content;

    /** 操作 IP（ip） */
    private String ip;

    /** 请求路径（uri） */
    private String uri;

    /** 接口耗时 ms（cost_ms） */
    private Integer costMs;

    /** 结果：1-成功  0-失败（status） */
    private Integer status;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

