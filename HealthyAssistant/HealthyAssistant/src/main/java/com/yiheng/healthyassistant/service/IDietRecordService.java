package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.dto.DietRecordDto;
import com.yiheng.healthyassistant.entity.DietRecord;
import com.yiheng.healthyassistant.vo.diet.DietDayVo;
import com.yiheng.healthyassistant.vo.diet.DietTodayVo;
import com.yiheng.healthyassistant.vo.dashboard.NutritionTodayVo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 饮食管理服务
 * 对应模块：【饮食管理】【数据看板-今日营养】
 *
 * @author 梁毅恒
 */
public interface IDietRecordService extends IService<DietRecord> {

    // ── 饮食管理模块 ─────────────────────────────────────────────

    /** 今日饮食总览，按餐次分组 + 营养汇总 + AI建议（GET /v1/diet/today）*/
    DietTodayVo getTodayOverview(Long userId);

    /** 添加单条饮食记录，返回含 id 的完整 VO（POST /v1/diet/record）*/
    DietTodayVo.DietItemVo addRecord(Long userId, DietRecordDto dto);

    /** 删除记录，校验 userId 防越权（DELETE /v1/diet/record/{id}）*/
    void deleteRecord(Long userId, Long recordId);

    /** 近 N 天每日热量 + 营养汇总，缺失日期补 0（GET /v1/diet/trend）*/
    List<DietDayVo> getCalorieTrend(Long userId, int days);

    /** 根据今日饮食 + 健康档案生成 AI 饮食建议（POST /v1/diet/ai-advice）*/
    String generateAiAdvice(Long userId);

    /**
     * AI 计算食物营养数据（POST /v1/diet/calc-nutrition）
     * 根据食物名称和食用量，返回 calories / proteinG / carbG / fatG
     */
    Map<String, BigDecimal> calcNutrition(String foodName, String amount);

    // ── 数据看板（内部调用）─────────────────────────────────────

    /** 今日各营养素合计（Dashboard Stats 和 NutritionToday 图表）*/
    NutritionTodayVo getTodayNutrition(Long userId);

    /** 统计用户某日热量总摄入（Dashboard Stats 卡片）*/
    BigDecimal getDailyCaloriesTotal(Long userId, LocalDate date);

    /** 获取用户饮食记录列表（内部复用）*/
    List<DietRecord> getUserDietRecords(Long userId, LocalDate startDate, LocalDate endDate);
}