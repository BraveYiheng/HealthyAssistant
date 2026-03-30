package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 体重/BMI 趋势点（近30天，X轴 MM-dd）
 *
 * @author 梁毅恒
 */
@Data
public class WeightPointVo {
    /** X 轴标签，格式 MM-dd */
    private String date;
    /** 体重 kg */
    private BigDecimal weight;
    /** BMI */
    private BigDecimal bmi;
}
