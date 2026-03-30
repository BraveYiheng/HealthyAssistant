package com.yiheng.healthyassistant.vo.assess;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 健康档案回显 VO（GET /v1/profile 响应体）
 *
 * 字段来源说明：
 *   health_profile 表：birthDate / gender / height / targetWeight /
 *                       activityLevel / goal / healthScore / aiAssessment
 *   weight_log 最新快照：weight / bmi（由 ProfileController.getProfile() 回填）
 *
 * 与前端 AssessView.vue form 对象的对应关系：
 *   birthDate     → form.birthDate
 *   gender        → form.gender（前端 String，onMounted 中转为 String(d.gender)）
 *   height        → form.height
 *   weight        → form.weight（首屏回显，用户修改后 BMI 实时重算）
 *   targetWeight  → form.targetWeight
 *   activityLevel → form.activityLevel
 *   goal          → form.goal（中文标签，按钮选中匹配）
 *   healthScore   → aiScore.value（AI 评分卡片）
 *   aiAssessment  → aiReport.value（AI 报告卡片）
 *
 * @author 梁毅恒
 */
@Data
public class HealthProfileVo {

    /** 出生日期，格式 yyyy-MM-dd */
    private String birthDate;

    /** 性别：0-保密 1-男 2-女 */
    private Integer gender;

    /** 身高 cm */
    private BigDecimal height;

    /**
     * 最新体重 kg（来自 weight_log 最近快照）
     * 前端 form.weight 初始化依赖此字段，不为 null 时回填输入框
     * 新用户尚未记录体重时为 null，前端显示默认占位值 65
     */
    private BigDecimal weight;

    /**
     * 最新 BMI（来自 weight_log，后端已用 weight/(height/100)² 计算好）
     * 前端 BMI 卡片首屏显示此值；用户修改 height 或 weight 输入框后，
     * 前端 computed bmi 实时覆盖，此字段仅作首屏回显用
     */
    private BigDecimal bmi;

    /** 目标体重 kg */
    private BigDecimal targetWeight;

    /** 活动水平：sedentary / light / moderate / active */
    private String activityLevel;

    /**
     * 健康目标（返回中文标签，与前端 goals 数组值一致）
     * DB 枚举 → 中文：
     *   lose_weight     → 减重
     *   maintain        → 保持体重
     *   gain_muscle     → 增肌
     *   improve_fitness → 提升体能
     */
    private String goal;

    /**
     * AI 综合健康评分 0-100
     * 未做过 AI 评估时为 null，前端评分卡片显示"—"
     */
    private Integer healthScore;

    /**
     * AI 评估报告（HTML 格式，前端 v-html 渲染）
     * 未做过 AI 评估时为 null，前端不显示报告卡片
     */
    private String aiAssessment;
}