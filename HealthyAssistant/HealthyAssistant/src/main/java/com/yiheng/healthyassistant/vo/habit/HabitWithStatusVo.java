package com.yiheng.healthyassistant.vo.habit;

import lombok.Data;

/**
 * 习惯条目（含今日打卡状态 + 连续天数 + 30天完成率）
 * 对应前端 HabitView.vue habits 数组元素
 *
 * @author 梁毅恒
 */
@Data
public class HabitWithStatusVo {

    /** 习惯 ID */
    private Long id;

    /** 图标 Emoji */
    private String icon;

    /** 习惯名称 */
    private String name;

    /** 今日是否已打卡（is_done=1）*/
    private Boolean doneToday;

    /** 连续打卡天数（从今天往前连续统计）*/
    private Integer consecutiveDays;

    /** 近30天完成率 0-100 */
    private Integer rate30;

    /** 目标坚持天数（来自 habit.target_days，默认21天） */
    private Integer targetDays;
}
