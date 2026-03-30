package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 今日营养摄入汇总（diet_record 当日所有餐次聚合）
 *
 * @author 梁毅恒
 */
@Data
public class NutritionTodayVo {
    /** 蛋白质 g，1位小数 */
    private BigDecimal proteinG;
    /** 碳水化合物 g，1位小数 */
    private BigDecimal carbG;
    /** 脂肪 g，1位小数 */
    private BigDecimal fatG;
    /** 总热量 kcal，1位小数 */
    private BigDecimal calories;
}
