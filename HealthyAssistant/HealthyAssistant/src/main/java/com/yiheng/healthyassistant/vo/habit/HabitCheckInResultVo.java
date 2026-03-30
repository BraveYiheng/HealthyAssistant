package com.yiheng.healthyassistant.vo.habit;

import lombok.Data;

/**
 * 打卡 / 取消打卡结果（POST /v1/habit/{id}/checkin 响应体）
 *
 * @author 梁毅恒
 */
@Data
public class HabitCheckInResultVo {
    private Long    habitId;
    /** 切换后的状态：true=已完成 false=未完成 */
    private Boolean isDone;
    /** 切换后最新连续打卡天数 */
    private Integer consecutiveDays;
}
