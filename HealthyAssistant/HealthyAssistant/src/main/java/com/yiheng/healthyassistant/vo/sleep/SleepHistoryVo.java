package com.yiheng.healthyassistant.vo.sleep;

import lombok.Data;

/**
 * 睡眠历史记录条目（GET /v1/sleep/history 列表元素）
 * 对应前端 SleepView.vue history 数组元素
 *
 * @author 梁毅恒
 */
@Data
public class SleepHistoryVo {

    /** 数据库记录 ID */
    private Long id;

    /** 日期标签，格式 MM-dd */
    private String date;

    /** 入睡时间，格式 HH:mm */
    private String bedTime;

    /** 起床时间，格式 HH:mm */
    private String wakeTime;

    /** 睡眠时长 小时，1位小数，如 7.5 */
    private Double hours;

    /** 睡眠质量 1-5 */
    private Integer quality;

    /** 夜间醒来次数 */
    private Integer wakeTimes;

    /** 备注 */
    private String note;

    /** 最新 AI 改善建议（仅最新一条记录附带，其余为 null）*/
    private String aiSuggestion;
}
