package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.dto.ExerciseRecordDto;
import com.yiheng.healthyassistant.entity.ExerciseRecord;
import com.yiheng.healthyassistant.vo.exercise.ExerciseRecordVo;
import com.yiheng.healthyassistant.vo.exercise.ExerciseWeekStatsVo;
import com.yiheng.healthyassistant.vo.dashboard.ExercisePointVo;

import java.time.LocalDate;
import java.util.List;

/**
 * 运动管理服务
 * 对应模块：【运动管理】【数据看板-运动趋势】
 *
 * @author 梁毅恒
 */
public interface IExerciseRecordService extends IService<ExerciseRecord> {

    // ── 运动管理模块 ─────────────────────────────────────────────

    /** 近期运动记录列表，按日期倒序（GET /v1/exercise/list）*/
    List<ExerciseRecordVo> getRecentRecords(Long userId, int limit);

    /** 添加运动记录，calories 为空时按 MET 估算（POST /v1/exercise/record）*/
    ExerciseRecordVo addRecord(Long userId, ExerciseRecordDto dto);

    /** 删除记录，校验越权（DELETE /v1/exercise/record/{id}）*/
    void deleteRecord(Long userId, Long recordId);

    /** 本周运动统计（GET /v1/exercise/week-stats）*/
    ExerciseWeekStatsVo getWeekStats(Long userId);

    /** 生成 AI 运动计划（POST /v1/exercise/ai-plan）*/
    String generateAiPlan(Long userId);

    /**
     * AI 估算运动消耗热量（POST /v1/exercise/calc-calories）
     * @param exerciseType 运动类型
     * @param exerciseName 运动名称（可为空）
     * @param durationMin  时长（分钟）
     * @param intensity    强度 low/moderate/high
     * @return 估算热量 kcal
     */
    double calcCalories(String exerciseType, String exerciseName, int durationMin, String intensity);

    // ── 数据看板（内部调用）─────────────────────────────────────

    /**
     * 近 N 天运动趋势，同日多条记录累加，缺失日期补 0
     * @param days 看板传 7
     */
    List<ExercisePointVo> getExerciseTrend(Long userId, int days);

    /** 获取用户运动记录列表（内部复用）*/
    List<ExerciseRecord> getUserExerciseRecords(Long userId, LocalDate startDate, LocalDate endDate);
}