package com.yiheng.healthyassistant.vo.exercise;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 运动记录条目（GET /v1/exercise/list 列表元素）
 * 对应前端 ExerciseView.vue records 数组元素
 *
 * @author 梁毅恒
 */
@Data
public class ExerciseRecordVo {

    /** 数据库记录 ID（删除时使用）*/
    private Long id;

    /** 日期标签，格式 MM-dd */
    private String date;

    /** 运动名称 */
    private String name;

    /** 运动类型 */
    private String type;

    /** 运动时长 分钟 */
    private Integer duration;

    /** 消耗热量 kcal */
    private BigDecimal calories;

    /** 运动强度：low / moderate / high */
    private String intensity;

    /** 步数（可为 null）*/
    private Integer steps;
}
