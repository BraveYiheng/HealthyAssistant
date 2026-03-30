package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.dto.HabitDto;
import com.yiheng.healthyassistant.entity.Habit;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.IHabitLogService;
import com.yiheng.healthyassistant.service.IHabitService;
import com.yiheng.healthyassistant.vo.habit.*;
import com.yiheng.healthyassistant.vo.dashboard.HeatmapCellVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 习惯管理 API
 *
 * @author 梁毅恒
 */
@Slf4j
@RestController
@RequestMapping("/v1/habit")
@RequiredArgsConstructor
public class HabitController {

    private final IHabitService    habitService;
    private final IHabitLogService habitLogService;

    /** GET /v1/habit/list — 习惯列表（含今日状态 + 连续天数 + 完成率 + 目标天数）*/
    @GetMapping("/list")
    public ApiResponse<List<HabitWithStatusVo>> getList() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(habitService.getUserHabitsWithStatus(userId));
    }

    /** GET /v1/habit/presets — 系统预设习惯（user_id=0，只读展示）*/
    @GetMapping("/presets")
    public ApiResponse<List<Habit>> getPresets() {
        return ApiResponse.success(habitService.getPresetHabits());
    }

    /** POST /v1/habit — 创建习惯（自定义 或 从预设复制到自己名下）*/
    @PostMapping
    public ApiResponse<Habit> createHabit(@RequestBody HabitDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(habitService.createCustomHabit(userId, dto));
    }

    /**
     * DELETE /v1/habit/{id} — 删除习惯
     * ★ 关键修复：用 try-catch 捕获业务异常，返回 200+失败码，
     *   而非 500，确保前端 axios 能进 then 分支读到错误信息并回滚 UI。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteHabit(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        try {
            habitService.deleteHabit(userId, id);
            return ApiResponse.success(null);
        } catch (IllegalArgumentException e) {
            log.warn("[Habit] 删除失败 userId={} habitId={} reason={}", userId, id, e.getMessage());
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    /** POST /v1/habit/{id}/checkin — 打卡 / 取消打卡（幂等切换）*/
    @PostMapping("/{id}/checkin")
    public ApiResponse<HabitCheckInResultVo> checkIn(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(habitLogService.toggleCheckIn(userId, id));
    }

    /** GET /v1/habit/stats — 今日完成统计 + 近30天综合完成率 */
    @GetMapping("/stats")
    public ApiResponse<HabitTodayStatsVo> getStats() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(habitLogService.getTodayStats(userId));
    }

    /** GET /v1/habit/progress — 各习惯近30天完成进度（进度条）*/
    @GetMapping("/progress")
    public ApiResponse<List<HabitProgressVo>> getProgress() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(habitService.getHabitProgress(userId));
    }

    /** GET /v1/habit/heatmap — 近90天打卡热力图 */
    @GetMapping("/heatmap")
    public ApiResponse<List<HeatmapCellVo>> getHeatmap() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(habitLogService.getHeatmap(userId, 90));
    }

    /**
     * POST /v1/habit/reset — 重置习惯
     * 清除用户当前所有习惯，按最新 sys_config 预设上限重新导入预设。
     * 打卡记录 habit_log 不受影响。
     */
    @PostMapping("/reset")
    public ApiResponse<Integer> resetHabits() {
        Long userId = SecurityUtil.getCurrentUserId();
        int count = habitService.resetPresetsForUser(userId);
        log.info("[Habit] userId={} 重置习惯完成，导入 {} 个", userId, count);
        return ApiResponse.success(count);
    }

    /**
     * PUT /v1/habit/reorder — 保存习惯排序
     * 请求体：[habitId1, habitId2, habitId3, ...] 按新顺序排列的 ID 列表
     */
    @PutMapping("/reorder")
    public ApiResponse<Void> reorder(@RequestBody List<Long> habitIds) {
        Long userId = SecurityUtil.getCurrentUserId();
        habitService.reorderHabits(userId, habitIds);
        return ApiResponse.success(null);
    }
}