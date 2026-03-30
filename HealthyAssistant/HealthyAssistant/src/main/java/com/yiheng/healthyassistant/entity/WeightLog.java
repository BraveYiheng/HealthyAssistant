package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体重历史日志表
 * 对应表：weight_log
 *
 * 设计说明：
 *   用户每次在健康评估页「保存档案」时，Service 层自动写入今日快照。
 *   UNIQUE KEY (user_id, log_date) 保证同日只有一条，重复保存自动覆盖。
 *   DashboardController 查此表生成体重趋势图，使用 forward-fill 算法
 *   填补无记录的日期，让曲线连续不断点。
 *
 * @author 梁毅恒
 */
@Data
@TableName("weight_log")
public class WeightLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 记录日期，与 userId 联合唯一 */
    private LocalDate logDate;

    /** 体重 kg */
    private BigDecimal weight;

    /** BMI，由 Service 层根据 health_profile.height 自动计算后写入 */
    private BigDecimal bmi;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
