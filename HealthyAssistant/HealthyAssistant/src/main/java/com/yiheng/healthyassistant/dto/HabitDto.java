package com.yiheng.healthyassistant.dto;

import lombok.Data;

/**
 * 创建自定义习惯请求体
 * 对应前端 HabitView.vue newHabit 对象
 *
 * @author 梁毅恒
 */
@Data
public class HabitDto {

    /** 图标 Emoji，如 "🏃" */
    private String icon;

    /** 习惯名称 */
    private String name;

    /**
     * 分类（可选，前端暂不填，默认 other）
     * diet / exercise / sleep / mental / other
     */
    private String category;

    /**
     * 目标坚持天数（可选，默认21天）
     */
    private Integer targetDays;
}