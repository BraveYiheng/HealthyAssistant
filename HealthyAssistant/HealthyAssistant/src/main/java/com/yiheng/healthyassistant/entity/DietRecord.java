package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 饮食记录表 (T3)
 * 对应模块：【饮食管理】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, record_date, meal_type, food_name,
 *  amount_g, calories, protein_g, carb_g, fat_g, ai_advice, created_at
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("diet_record")
public class DietRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 记录日期（record_date） */
    private LocalDate recordDate;

    /** 餐次：breakfast / lunch / dinner / snack（meal_type） */
    private String mealType;

    /** 食物名称（food_name） */
    private String foodName;

    /** 食物摄入量 g（amount_g） */
    private BigDecimal amountG;

    /** 热量 kcal（calories） */
    private BigDecimal calories;

    /** 蛋白质 g（protein_g） */
    private BigDecimal proteinG;

    /** 碳水化合物 g（carb_g） */
    private BigDecimal carbG;

    /** 脂肪 g（fat_g） */
    private BigDecimal fatG;

    /** AI 个性化饮食建议（ai_advice） */
    private String aiAdvice;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

