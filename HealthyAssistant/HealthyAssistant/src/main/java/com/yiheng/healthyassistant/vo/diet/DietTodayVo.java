package com.yiheng.healthyassistant.vo.diet;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 今日饮食总览（GET /v1/diet/today 响应体）
 * 对应前端 DietView.vue meals + totals
 *
 * @author 梁毅恒
 */
@Data
public class DietTodayVo {

    /**
     * 按餐次分组的食物列表
     * key：breakfast / lunch / dinner / snack
     * value：该餐次的食物条目列表
     */
    private Map<String, List<DietItemVo>> meals;

    /** 今日合计蛋白质 g */
    private BigDecimal totalProtein;

    /** 今日合计碳水 g */
    private BigDecimal totalCarb;

    /** 今日合计脂肪 g */
    private BigDecimal totalFat;

    /** 今日合计热量 kcal */
    private BigDecimal totalCalories;

    /** 最新 AI 饮食建议（可为 null）*/
    private String aiAdvice;

    // ── 内部类：单条食物条目 ───────────────────────────────────

    @Data
    public static class DietItemVo {
        /** 数据库记录 ID（前端删除时使用）*/
        private Long id;
        private String foodName;
        /** 食用量原始字符串，如 "150g" */
        private String amount;
        private BigDecimal calories;
        private BigDecimal proteinG;
        private BigDecimal carbG;
        private BigDecimal fatG;
    }
}
