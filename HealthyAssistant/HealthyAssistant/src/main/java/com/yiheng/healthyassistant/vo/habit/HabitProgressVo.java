package com.yiheng.healthyassistant.vo.habit;

import lombok.Data;

/**
 * 各习惯近30天完成进度（进度条数据）
 *
 * @author 梁毅恒
 */
@Data
public class HabitProgressVo {
    private Long   habitId;
    private String icon;
    private String name;
    /** 目标天数（来自 habit.target_days）*/
    private Integer targetDays;
    /**
     * 从习惯创建日到今天的实际天数（含今天，最大值 = targetDays）。
     * 前端用于展示"已加入 X 天 / 目标 Y 天"。
     */
    private Integer elapsedDays;
    /** 近目标天数内已完成天数 */
    private Integer doneDays;
    /** 完成率：doneDays / targetDays，0-100 */
    private Integer rate;
}