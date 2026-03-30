package com.yiheng.healthyassistant.vo.exercise;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 本周运动统计卡片（GET /v1/exercise/week-stats 响应体）
 * 对应前端 ExerciseView.vue weekStats
 *
 * @author 梁毅恒
 */
@Data
public class ExerciseWeekStatsVo {

    /** 本周累计运动时长 分钟 */
    private Integer totalDuration;

    /** 本周累计消耗热量 kcal */
    private BigDecimal totalCalories;

    /** 本周运动次数 */
    private Integer sessionCount;
}
