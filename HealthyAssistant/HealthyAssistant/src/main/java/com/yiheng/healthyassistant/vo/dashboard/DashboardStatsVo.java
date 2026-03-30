package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 看板顶部四张卡片指标
 * 由 DashboardController 直接从三个 Service 取值拼装，无需下沉到 Service 层
 *
 * @author 梁毅恒
 */
@Data
public class DashboardStatsVo {

    /** 当前体重 kg（来自 health_profile） */
    private BigDecimal weight;

    /** 目标体重 kg，未设置为 null（来自 health_profile） */
    private BigDecimal targetWeight;

    /** AI 健康评分 0-100，未评估为 null（来自 health_profile） */
    private Integer healthScore;

    /** 最近一次睡眠时长 小时，1位小数，无记录为 0.0（来自 sleep_record） */
    private Double sleepHours;

    /** 最近一次睡眠质量 1-5，0=无记录（来自 sleep_record） */
    private Integer sleepQuality;

    /** 今日热量摄入 kcal（来自 diet_record） */
    private BigDecimal calories;
}
