package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.entity.HabitLog;
import com.yiheng.healthyassistant.vo.habit.HabitCheckInResultVo;
import com.yiheng.healthyassistant.vo.habit.HabitTodayStatsVo;
import com.yiheng.healthyassistant.vo.dashboard.HeatmapCellVo;

import java.time.LocalDate;
import java.util.List;

/**
 * 习惯打卡服务
 * 对应模块：【习惯管理】【数据看板-热力图】
 *
 * @author 梁毅恒
 */
public interface IHabitLogService extends IService<HabitLog> {

    // ── 习惯管理模块 ─────────────────────────────────────────────

    /**
     * 打卡 / 取消打卡（幂等切换，POST /v1/habit/{id}/checkin）
     * UNIQUE KEY 保证同日不重复，已打卡则切换 is_done
     */
    HabitCheckInResultVo toggleCheckIn(Long userId, Long habitId);

    /** 今日完成统计（GET /v1/habit/stats）*/
    HabitTodayStatsVo getTodayStats(Long userId);

    /**
     * 计算某习惯连续打卡天数
     * 从今天往前逐日检查 is_done=1，遇断点停止
     */
    int calcConsecutiveDays(Long userId, Long habitId);

    /** 指定范围内 is_done=1 的打卡记录（内部复用）*/
    List<HabitLog> getDoneLogsByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

    // ── 数据看板（内部调用）─────────────────────────────────────

    /**
     * 近 N 天习惯打卡热力图，0-4 等级
     * @param days 看板传 90
     */
    List<HeatmapCellVo> getHeatmap(Long userId, int days);

}
