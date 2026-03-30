package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运动记录表 (T4)
 * 对应模块：【运动管理】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, record_date, exercise_name, exercise_type,
 *  duration_min, steps, calories_burned, intensity, note, ai_plan, created_at
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("exercise_record")
public class ExerciseRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 记录日期（record_date） */
    private LocalDate recordDate;

    /** 运动名称（exercise_name） */
    private String exerciseName;

    /** 运动类型：walking / running / cycling / gym / yoga / other（exercise_type） */
    private String exerciseType;

    /** 运动时长 分钟（duration_min） */
    private Integer durationMin;

    /** 当日步数（steps） */
    private Integer steps;

    /** 消耗热量 kcal（calories_burned） */
    private BigDecimal caloriesBurned;

    /** 运动强度：low / moderate / high（intensity） */
    private String intensity;

    /** 备注（note） */
    private String note;

    /** AI 运动计划建议（ai_plan） */
    private String aiPlan;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

