package com.yiheng.healthyassistant.dto;

import lombok.Data;

/**
 * 保存睡眠记录请求体
 * 对应前端 SleepView.vue form 对象
 *
 * @author 梁毅恒
 */
@Data
public class SleepRecordDto {

    /**
     * 入睡时间，格式 yyyy-MM-ddTHH:mm（datetime-local 输入框）
     * 示例：2026-03-06T23:15
     */
    private String bedTime;

    /**
     * 起床时间，格式同上
     * 示例：2026-03-07T07:30
     */
    private String wakeTime;

    /**
     * 睡眠质量自评：1-很差 2-差 3-一般 4-良好 5-很好
     */
    private Integer quality;

    /** 夜间醒来次数，默认 0 */
    private Integer awakenings;

    /** 备注（可选）*/
    private String note;
}
