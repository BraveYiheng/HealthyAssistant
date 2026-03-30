package com.yiheng.healthyassistant.vo.diet;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 近7天每日饮食汇总（GET /v1/diet/trend 单点）
 *
 * @author 梁毅恒
 */
@Data
public class DietDayVo {

    /** X 轴标签，格式 MM-dd */
    private String date;

    /** 当日总热量 kcal，无记录为 0 */
    private BigDecimal calories;

    /** 当日总蛋白质 g */
    private BigDecimal protein;

    /** 当日总碳水 g */
    private BigDecimal carb;

    /** 当日总脂肪 g */
    private BigDecimal fat;
}
