package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康档案表（静态基础信息）
 * 对应表：health_profile
 *
 * 重构说明：
 *   删除了原来的 weight / bmi 字段。
 *   体重随每次称重变化，不该存在静态档案里。
 *   现在由 WeightLog 表专门记录每日体重快照，看板趋势图查那张表。
 *
 * @author 梁毅恒
 */
@Data
@TableName("health_profile")
public class HealthProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID，与 sys_user 1:1 */
    private Long userId;

    /** 出生日期 */
    private LocalDate birthDate;

    /** 性别：0-保密 1-男 2-女 */
    private Byte gender;

    /**
     * 身高 cm（保留在此，身高极少变化）
     * Service 层保存体重快照时，用此值计算 BMI 写入 weight_log
     */
    private BigDecimal height;

    /** 活动水平：sedentary / light / moderate / active */
    private String activityLevel;

    /** 健康目标：lose_weight / maintain / gain_muscle / improve_fitness */
    private String healthGoal;

    /** 目标体重 kg */
    private BigDecimal targetWeight;

    /** AI 综合健康评分（0-100），调用 AI 评估后写入 */
    private Byte healthScore;


    /** AI 综合评估报告全文，调用 AI 评估后写入 */
    @TableField(value = "ai_assessment", jdbcType = org.apache.ibatis.type.JdbcType.VARCHAR)
    private String aiAssessment;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
