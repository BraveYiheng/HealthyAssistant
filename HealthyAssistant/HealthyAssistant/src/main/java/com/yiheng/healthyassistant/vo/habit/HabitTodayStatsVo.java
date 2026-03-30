package com.yiheng.healthyassistant.vo.habit;

import lombok.Data;

/**
 * 今日习惯完成情况统计（GET /v1/habit/stats 响应体）
 *
 * @author 梁毅恒
 */
@Data
public class HabitTodayStatsVo {

    /** 用户习惯总数 */
    private Integer totalCount;

    /** 今日已完成数 */
    private Integer doneCount;

    /** 今日完成率 0-100 */
    private Integer rate;

    /** 近30天综合完成率 0-100 */
    private Integer rate30;

    /** 各习惯连续天数总和（前端显示"共坚持 N 天次"）*/
    private Integer totalStreakDays;
}
