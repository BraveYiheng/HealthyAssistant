package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 睡眠记录表 (T5)
 * 对应模块：【睡眠管理】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, sleep_date, sleep_start, sleep_end,
 *  duration_min, quality, wake_times, note, ai_suggestion, created_at
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sleep_record")
public class SleepRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 入睡日期（sleep_date） */
    private LocalDate sleepDate;

    /** 入睡时间（sleep_start） */
    private LocalDateTime sleepStart;

    /** 起床时间（sleep_end） */
    private LocalDateTime sleepEnd;

    /** 睡眠时长 分钟（duration_min） */
    private Integer durationMin;

    /** 睡眠质量：1-很差  2-差  3-一般  4-良好  5-很好（quality） */
    private Integer quality;

    /** 夜间醒来次数（wake_times） */
    private Integer wakeTimes;

    /** 备注（note） */
    private String note;

    /** AI 睡眠分析与改善建议（ai_suggestion） */
    private String aiSuggestion;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

