package com.yiheng.healthyassistant.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 健康档案保存请求体
 * 对应前端 AssessView.vue form 对象
 *
 * @author 梁毅恒
 */
@Data
public class HealthProfileDto {

    /** 出生日期，格式 yyyy-MM-dd */
    private String birthDate;

    /** 性别：0-保密 1-男 2-女 */
    private Integer gender;

    /** 身高 cm */
    private BigDecimal height;

    /** 当前体重 kg */
    private BigDecimal weight;

    /** 目标体重 kg */
    private BigDecimal targetWeight;

    /**
     * 活动水平
     * sedentary / light / moderate / active
     */
    private String activityLevel;

    /**
     * 健康目标（前端传中文标签，Service 层映射为 DB 枚举值）
     * 减重 → lose_weight
     * 保持体重 → maintain
     * 增肌 → gain_muscle
     * 提升体能 → improve_fitness
     */
    private String goal;
}
