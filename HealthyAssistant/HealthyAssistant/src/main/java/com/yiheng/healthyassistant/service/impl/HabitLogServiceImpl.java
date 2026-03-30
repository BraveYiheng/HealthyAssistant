package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.entity.Habit;
import com.yiheng.healthyassistant.entity.HabitLog;
import com.yiheng.healthyassistant.mapper.HabitLogMapper;
import com.yiheng.healthyassistant.mapper.HabitMapper;
import com.yiheng.healthyassistant.service.IHabitLogService;
import com.yiheng.healthyassistant.vo.habit.HabitCheckInResultVo;
import com.yiheng.healthyassistant.vo.habit.HabitTodayStatsVo;
import com.yiheng.healthyassistant.vo.dashboard.HeatmapCellVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 习惯打卡服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HabitLogServiceImpl extends ServiceImpl<HabitLogMapper, HabitLog>
        implements IHabitLogService {

    private final HabitMapper habitMapper;

    // ── 打卡 / 取消打卡 ──────────────────────────────────────────────────────────

    @Override
    public HabitCheckInResultVo toggleCheckIn(Long userId, Long habitId) {
        LocalDate today = LocalDate.now();
        HabitLog habitLog = this.getOne(new LambdaQueryWrapper<HabitLog>()
                .eq(HabitLog::getUserId,  userId)
                .eq(HabitLog::getHabitId, habitId)
                .eq(HabitLog::getLogDate, today));

        if (habitLog == null) {
            // 首次打卡：新建记录，is_done=1
            habitLog = new HabitLog();
            habitLog.setUserId(userId);
            habitLog.setHabitId(habitId);
            habitLog.setLogDate(today);
            habitLog.setIsDone(1);   // 修复：直接写 int 字面量，去掉 (Integer) 强转
            this.save(habitLog);
            log.info("[HabitLog] 用户 {} 打卡 habitId={}", userId, habitId);
        } else {
            // 已存在：切换状态
            int newDone = habitLog.getIsDone() == 1 ? 0 : 1;
            habitLog.setIsDone(newDone);
            this.updateById(habitLog);
            log.info("[HabitLog] 用户 {} {}打卡 habitId={}", userId,
                    newDone == 1 ? "" : "取消", habitId);
        }

        HabitCheckInResultVo vo = new HabitCheckInResultVo();
        vo.setHabitId(habitId);
        vo.setIsDone(habitLog.getIsDone() == 1);
        vo.setConsecutiveDays(calcConsecutiveDays(userId, habitId));
        return vo;
    }

    // ── 今日统计 ──────────────────────────────────────────────────────────────────

    @Override
    public HabitTodayStatsVo getTodayStats(Long userId) {
        // 用户所有启用中的习惯
        List<Habit> habits = habitMapper.selectList(new LambdaQueryWrapper<Habit>()
                .eq(Habit::getUserId, userId)
                .eq(Habit::getStatus, 1));
        int totalCount = habits.size();

        // 今日已完成数
        long doneCount = this.count(new LambdaQueryWrapper<HabitLog>()
                .eq(HabitLog::getUserId,  userId)
                .eq(HabitLog::getLogDate, LocalDate.now())
                .eq(HabitLog::getIsDone,  1));

        // ── 各习惯平均完成进度（替代"近30天综合完成率"）────────────────────────
        // 对每个习惯单独计算：已完成天数 / 目标天数，再取算术平均
        // 分母用 targetDays（由用户自己设定），语义最清晰
        LocalDate today30 = LocalDate.now();
        int rate30 = 0;
        if (totalCount > 0) {
            int rateSum = 0;
            for (Habit h : habits) {
                int target = h.getTargetDays() != null ? h.getTargetDays() : 21;
                LocalDate habitStart = today30.minusDays(target - 1L);
                long done = this.count(new LambdaQueryWrapper<HabitLog>()
                        .eq(HabitLog::getUserId,  userId)
                        .eq(HabitLog::getHabitId, h.getId())
                        .eq(HabitLog::getIsDone,  1)
                        .between(HabitLog::getLogDate, habitStart, today30));
                rateSum += (int) Math.min(100, Math.round(done * 100.0 / target));
            }
            rate30 = (int) Math.round((double) rateSum / totalCount);
        }

        // 各习惯最长单项连续天数（用于副标题"最长连续X天"）
        int totalStreak = 0;
        for (Habit h : habits) {
            totalStreak = Math.max(totalStreak, calcConsecutiveDays(userId, h.getId()));
        }

        HabitTodayStatsVo vo = new HabitTodayStatsVo();
        vo.setTotalCount(totalCount);
        vo.setDoneCount((int) doneCount);
        vo.setRate(totalCount > 0
                ? (int) Math.round(doneCount * 100.0 / totalCount) : 0);
        vo.setRate30(rate30);
        vo.setTotalStreakDays(totalStreak);
        return vo;
    }

    // ── 连续天数计算 ──────────────────────────────────────────────────────────────

    @Override
    public int calcConsecutiveDays(Long userId, Long habitId) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(89);

        List<HabitLog> logs = this.list(new LambdaQueryWrapper<HabitLog>()
                .eq(HabitLog::getUserId,  userId)
                .eq(HabitLog::getHabitId, habitId)
                .between(HabitLog::getLogDate, start, today)
                .orderByDesc(HabitLog::getLogDate));

        Map<LocalDate, Integer> doneByDate = logs.stream()
                .collect(Collectors.toMap(
                        HabitLog::getLogDate,
                        l -> l.getIsDone() != null ? l.getIsDone() : 0,
                        (a, b) -> a));

        // ★ 关键修正：今天若未打卡，允许从昨天开始计算连续天数
        // 场景：今日还没打卡，但昨天及之前连续完成 → 仍应展示历史连续天数
        int startOffset = doneByDate.getOrDefault(today, 0) == 1 ? 0 : 1;

        int streak = 0;
        for (int i = startOffset; i < 90; i++) {
            LocalDate d = today.minusDays(i);
            if (doneByDate.getOrDefault(d, 0) == 1) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    // ── 范围查询（内部复用）───────────────────────────────────────────────────────

    @Override
    public List<HabitLog> getDoneLogsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        if (userId == null) return List.of();
        return this.list(new LambdaQueryWrapper<HabitLog>()
                .eq(HabitLog::getUserId, userId)
                .eq(HabitLog::getIsDone, 1)
                .between(HabitLog::getLogDate, startDate, endDate)
                .orderByAsc(HabitLog::getLogDate));
    }

    // ── 热力图（数据看板调用）────────────────────────────────────────────────────

    @Override
    public List<HeatmapCellVo> getHeatmap(Long userId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);

        List<HabitLog> doneLogs = getDoneLogsByDateRange(userId, start, today);
        Map<LocalDate, Long> countByDate = doneLogs.stream()
                .collect(Collectors.groupingBy(HabitLog::getLogDate, Collectors.counting()));

        // 热力图等级动态归一化（最多完成习惯数对应 level=4）
        long maxCount = countByDate.values().stream().max(Long::compareTo).orElse(1L);

        List<HeatmapCellVo> heatmap = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            long count = countByDate.getOrDefault(d, 0L);
            int level = count > 0
                    ? (int) Math.max(1, Math.round(4.0 * count / maxCount)) : 0;
            HeatmapCellVo cell = new HeatmapCellVo();
            cell.setDate(d.toString());
            cell.setLevel(level);
            heatmap.add(cell);
        }
        return heatmap;
    }
}