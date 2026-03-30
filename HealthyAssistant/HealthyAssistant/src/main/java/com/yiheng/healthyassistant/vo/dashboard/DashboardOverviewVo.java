package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;
import java.util.List;

/**
 * 数据看板总览 VO（与前端 dashboard.ts DashboardOverview 接口一一对应）
 *
 * @author 梁毅恒
 */
@Data
public class DashboardOverviewVo {

    /** 四张卡片核心指标（Controller 层直接拼装） */
    private DashboardStatsVo stats;

    /** 近30天体重/BMI趋势（来自 IHealthProfileService） */
    private List<WeightPointVo> weightTrend;

    /** 近7天睡眠趋势，含质量评分（来自 ISleepRecordService） */
    private List<SleepPointVo> sleepTrend;

    /** 近7天运动趋势，步数+消耗热量（来自 IExerciseRecordService） */
    private List<ExercisePointVo> exerciseTrend;

    /** 今日营养摄入汇总（来自 IDietRecordService） */
    private NutritionTodayVo nutritionToday;

    /** 近90天习惯打卡热力图（来自 IHabitLogService） */
    private List<HeatmapCellVo> heatmap;
}
