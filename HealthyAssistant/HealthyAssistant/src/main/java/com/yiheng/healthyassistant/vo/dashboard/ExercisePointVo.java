package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;

/**
 * 运动趋势点（近7天，X轴 MM-dd）
 *
 * @author 梁毅恒
 */
@Data
public class ExercisePointVo {
    /** X 轴标签，格式 MM-dd */
    private String date;
    /** 当日步数，同日多条已累加 */
    private Integer steps;
    /** 当日消耗热量 kcal，同日多条已累加，1位小数 */
    private Double caloriesBurned;
}
