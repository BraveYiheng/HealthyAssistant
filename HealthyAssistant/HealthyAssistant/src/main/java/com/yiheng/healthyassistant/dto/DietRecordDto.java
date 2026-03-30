package com.yiheng.healthyassistant.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 添加饮食记录请求体
 * 对应前端 DietView.vue newFood 对象
 *
 * @author 梁毅恒
 */
@Data
public class DietRecordDto {

    /**
     * 餐次：breakfast / lunch / dinner / snack
     */
    private String mealType;

    /** 食物名称 */
    private String foodName;

    /**
     * 食用量字符串，如 "150g"（Service 层解析数字部分存 amount_g）
     * 也可直接传数字，Service 兼容两种格式
     */
    private String amount;

    /** 热量 kcal */
    private BigDecimal calories;

    /** 蛋白质 g（可选，前端暂不采集，留空为 null）*/
    private BigDecimal proteinG;

    /** 碳水化合物 g（可选）*/
    private BigDecimal carbG;

    /** 脂肪 g（可选）*/
    private BigDecimal fatG;
}
