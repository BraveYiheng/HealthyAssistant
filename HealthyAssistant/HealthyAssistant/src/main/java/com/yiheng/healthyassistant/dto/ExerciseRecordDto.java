package com.yiheng.healthyassistant.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 添加运动记录请求体
 * 对应前端 ExerciseView.vue form 对象
 *
 * @author 梁毅恒
 */
@Data
public class ExerciseRecordDto {

    /** 运动名称，如"清晨快走" */
    private String exerciseName;

    /**
     * 运动类型：walking / running / cycling / gym / yoga / other
     */
    private String exerciseType;

    /** 运动时长 分钟 */
    private Integer durationMin;

    /**
     * 运动强度：low / moderate / high
     */
    private String intensity;

    /** 当日步数（可选）*/
    private Integer steps;

    /**
     * 消耗热量 kcal（可选）
     * 若为空，Service 层按 MET × 体重(70kg默认) × 时长 自动估算
     */
    private BigDecimal caloriesBurned;

    /** 备注（可选）*/
    private String note;
}
