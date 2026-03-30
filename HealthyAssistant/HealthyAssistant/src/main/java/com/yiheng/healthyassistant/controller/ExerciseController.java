package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.dto.ExerciseRecordDto;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.IExerciseRecordService;
import com.yiheng.healthyassistant.vo.exercise.ExerciseRecordVo;
import com.yiheng.healthyassistant.vo.exercise.ExerciseWeekStatsVo;
import com.yiheng.healthyassistant.vo.dashboard.ExercisePointVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 运动管理 API
 * 对应模块：【运动管理】
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/exercise")
@RequiredArgsConstructor
public class ExerciseController {

    private final IExerciseRecordService exerciseService;

    /** GET /v1/exercise/list — 近期运动记录（表格）*/
    @GetMapping("/list")
    public ApiResponse<List<ExerciseRecordVo>> getList() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(exerciseService.getRecentRecords(userId, 15));
    }

    /** POST /v1/exercise/record — 添加运动记录 */
    @PostMapping("/record")
    public ApiResponse<ExerciseRecordVo> addRecord(@RequestBody ExerciseRecordDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(exerciseService.addRecord(userId, dto));
    }

    /** DELETE /v1/exercise/record/{id} — 删除记录 */
    @DeleteMapping("/record/{id}")
    public ApiResponse<Void> deleteRecord(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        exerciseService.deleteRecord(userId, id);
        return ApiResponse.success(null);
    }

    /** GET /v1/exercise/week-stats — 本周统计卡片 */
    @GetMapping("/week-stats")
    public ApiResponse<ExerciseWeekStatsVo> getWeekStats() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(exerciseService.getWeekStats(userId));
    }

    /** GET /v1/exercise/trend — 近7天消耗热量趋势（图表）*/
    @GetMapping("/trend")
    public ApiResponse<List<ExercisePointVo>> getTrend() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(exerciseService.getExerciseTrend(userId, 7));
    }

    /** POST /v1/exercise/ai-plan — 生成 AI 运动计划 */
    @PostMapping("/ai-plan")
    public ApiResponse<String> getAiPlan() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(exerciseService.generateAiPlan(userId));
    }

    /** POST /v1/exercise/calc-calories — AI 估算运动消耗热量
     *  请求体：{ "exerciseType":"running","exerciseName":"慢跑","durationMin":30,"intensity":"moderate" }
     *  响应体：{ "calories": 245.5 }
     */
    @PostMapping("/calc-calories")
    public ApiResponse<Map<String, Object>> calcCalories(@RequestBody Map<String, Object> body) {
        String exerciseType = String.valueOf(body.getOrDefault("exerciseType", "other"));
        String exerciseName = String.valueOf(body.getOrDefault("exerciseName", ""));
        int    durationMin  = Integer.parseInt(String.valueOf(body.getOrDefault("durationMin", 30)));
        String intensity    = String.valueOf(body.getOrDefault("intensity", "moderate"));
        double calories = exerciseService.calcCalories(exerciseType, exerciseName, durationMin, intensity);
        return ApiResponse.success(Map.of("calories", calories));
    }
}