package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.dto.SleepRecordDto;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.ISleepRecordService;
import com.yiheng.healthyassistant.vo.sleep.SleepHistoryVo;
import com.yiheng.healthyassistant.vo.dashboard.SleepPointVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 睡眠管理 API
 * 对应模块：【睡眠管理】
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/sleep")
@RequiredArgsConstructor
public class SleepController {

    private final ISleepRecordService sleepService;

    /** POST /v1/sleep/record — 保存睡眠记录（同日自动覆盖）*/
    @PostMapping("/record")
    public ApiResponse<SleepHistoryVo> saveRecord(@RequestBody SleepRecordDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(sleepService.saveRecord(userId, dto));
    }

    /** GET /v1/sleep/history — 睡眠历史记录（初始化表格）*/
    @GetMapping("/history")
    public ApiResponse<List<SleepHistoryVo>> getHistory() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(sleepService.getHistory(userId, 15));
    }

    /** GET /v1/sleep/trend — 近7天睡眠趋势（图表）*/
    @GetMapping("/trend")
    public ApiResponse<List<SleepPointVo>> getTrend() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(sleepService.getSleepTrend(userId, 7));
    }

    /** POST /v1/sleep/ai-analysis — AI 睡眠分析 */
    @PostMapping("/ai-analysis")
    public ApiResponse<String> getAiAnalysis() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(sleepService.generateAiAnalysis(userId));
    }
}