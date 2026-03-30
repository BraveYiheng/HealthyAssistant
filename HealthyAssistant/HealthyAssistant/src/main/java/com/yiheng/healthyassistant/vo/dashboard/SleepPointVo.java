package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;

/**
 * 睡眠趋势点（近7天，X轴 MM-dd）
 *
 * @author 梁毅恒
 */
@Data
public class SleepPointVo {
    /** X 轴标签，格式 MM-dd */
    private String date;
    /** 睡眠时长 小时，1位小数，无记录为 0.0 */
    private Double hours;
    /** 睡眠质量 1-5，0=无记录 */
    private Integer quality;
}
