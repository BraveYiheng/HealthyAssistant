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
 * 习惯打卡表 (T7)
 * 对应模块：【习惯管理】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, habit_id, log_date, is_done, note, created_at
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("habit_log")
public class HabitLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 习惯ID（habit_id） */
    private Long habitId;

    /** 打卡日期（log_date） */
    private LocalDate logDate;

    /** 是否完成：1-完成  0-未完成（is_done） */
    private Integer isDone;

    /** 备注（note） */
    private String note;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

