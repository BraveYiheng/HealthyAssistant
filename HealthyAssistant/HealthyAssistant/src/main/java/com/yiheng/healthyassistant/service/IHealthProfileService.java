package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.entity.HealthProfile;
import com.yiheng.healthyassistant.entity.WeightLog;

import java.math.BigDecimal;
import java.util.List;

/**
 * 健康档案服务接口
 * 对应模块：【健康评估】【数据看板-体重趋势】
 *
 * @author 梁毅恒
 */
public interface IHealthProfileService extends IService<HealthProfile> {

    /**
     * 获取用户健康档案，不存在返回 null
     */
    HealthProfile getUserProfile(Long userId);

    /**
     * 保存或更新健康档案（PUT /v1/profile）
     *
     * 职责：
     *   1. saveOrUpdate health_profile 静态字段
     *   2. 若 weight != null，自动计算 BMI 并向 weight_log 写入今日快照
     *      （同日重复调用自动覆盖，不会产生重复行）
     *
     * @param profile 档案字段（不含 weight/bmi，这两个字段已移至 weight_log）
     * @param weight  本次输入的体重（可为 null，null 时跳过快照写入）
     */
    void saveProfile(Long userId, HealthProfile profile, BigDecimal weight);

    /**
     * 执行 AI 综合评估，将 health_score + ai_assessment 写回 health_profile
     * 当前为占位实现，TODO: 替换为真实 AI API 调用
     */
    void runAiAssessment(Long userId);

    /**
     * 近 N 天体重/BMI 趋势（数据来自 weight_log）
     *
     * Forward-fill 算法：
     *   有快照的日期 → 真实值
     *   无快照的日期 → 沿用前一天的值（保持曲线连续）
     *   范围内完全无记录 → 返回空列表，前端显示"暂无数据"
     *
     * @param days 看板传 30
     */
    List<WeightLog> getWeightTrend(Long userId, int days);
}
