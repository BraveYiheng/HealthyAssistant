package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.dto.SleepRecordDto;
import com.yiheng.healthyassistant.entity.SleepRecord;
import com.yiheng.healthyassistant.vo.sleep.SleepHistoryVo;
import com.yiheng.healthyassistant.vo.dashboard.SleepPointVo;

import java.time.LocalDate;
import java.util.List;

/**
 * 睡眠管理服务
 * 对应模块：【睡眠管理】【数据看板-睡眠趋势】
 *
 * @author 梁毅恒
 */
public interface ISleepRecordService extends IService<SleepRecord> {

    // ── 睡眠管理模块 ─────────────────────────────────────────────

    /**
     * 保存或更新当日睡眠记录（POST /v1/sleep/record）
     * 自动计算 duration_min；同一用户同日期自动 upsert
     */
    SleepHistoryVo saveRecord(Long userId, SleepRecordDto dto);

    /** 历史记录列表，按日期倒序（GET /v1/sleep/history）*/
    List<SleepHistoryVo> getHistory(Long userId, int limit);

    /**
     * 生成 AI 睡眠分析，基于近7天数据（POST /v1/sleep/ai-analysis）
     * 接入智谱 AI，失败时降级为模板文案
     */
    String generateAiAnalysis(Long userId);

    // ── 数据看板（内部调用）─────────────────────────────────────

    /**
     * 近 N 天睡眠趋势，缺失日期补 0
     * @param days 看板传 7
     */
    List<SleepPointVo> getSleepTrend(Long userId, int days);

    /** 获取用户睡眠记录列表（内部复用）*/
    List<SleepRecord> getUserSleepRecords(Long userId, LocalDate startDate, LocalDate endDate);
}