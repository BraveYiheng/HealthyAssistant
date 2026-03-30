package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.dto.HabitDto;
import com.yiheng.healthyassistant.entity.Habit;
import com.yiheng.healthyassistant.entity.HabitLog;
import com.yiheng.healthyassistant.entity.SysConfig;
import com.yiheng.healthyassistant.mapper.HabitMapper;
import com.yiheng.healthyassistant.mapper.SysConfigMapper;
import com.yiheng.healthyassistant.service.IHabitLogService;
import com.yiheng.healthyassistant.service.IHabitService;
import com.yiheng.healthyassistant.vo.habit.HabitProgressVo;
import com.yiheng.healthyassistant.vo.habit.HabitWithStatusVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 习惯定义服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HabitServiceImpl extends ServiceImpl<HabitMapper, Habit>
        implements IHabitService {

    private final IHabitLogService habitLogService;
    private final SysConfigMapper  sysConfigMapper;

    @Override
    public List<HabitWithStatusVo> getUserHabitsWithStatus(Long userId) {
        List<Habit> habits = this.list(new LambdaQueryWrapper<Habit>()
                .eq(Habit::getUserId, userId)
                .eq(Habit::getStatus, 1)
                .orderByAsc(Habit::getSort)
                .orderByDesc(Habit::getId));
        if (habits.isEmpty()) return List.of();

        LocalDate today = LocalDate.now();

        // 批量查今日打卡（一次 SQL，避免 N+1）
        List<HabitLog> todayLogs = habitLogService.list(new LambdaQueryWrapper<HabitLog>()
                .eq(HabitLog::getUserId, userId)
                .eq(HabitLog::getLogDate, today));
        Set<Long> doneTodayIds = todayLogs.stream()
                .filter(l -> l.getIsDone() != null && l.getIsDone() == 1)
                .map(HabitLog::getHabitId)
                .collect(Collectors.toSet());

        // 批量查近30天完成记录（一次 SQL）
        LocalDate start30 = today.minusDays(29);
        List<HabitLog> logs30 = habitLogService.getDoneLogsByDateRange(userId, start30, today);
        Map<Long, Long> doneCountByHabit = logs30.stream()
                .collect(Collectors.groupingBy(HabitLog::getHabitId, Collectors.counting()));

        List<HabitWithStatusVo> result = new ArrayList<>(habits.size());
        for (Habit h : habits) {
            HabitWithStatusVo vo = new HabitWithStatusVo();
            vo.setId(h.getId());
            vo.setIcon(h.getIcon());
            vo.setName(h.getName());
            vo.setDoneToday(doneTodayIds.contains(h.getId()));
            // ★ 后端实时计算连续打卡天数
            vo.setConsecutiveDays(habitLogService.calcConsecutiveDays(userId, h.getId()));
            long doneDays = doneCountByHabit.getOrDefault(h.getId(), 0L);
            vo.setRate30((int) Math.round(doneDays * 100.0 / 30));
            // ★ 设置目标天数（来自 habit.target_days，默认21天）
            vo.setTargetDays(h.getTargetDays() != null ? h.getTargetDays() : 21);
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<Habit> getPresetHabits() {
        return this.list(new LambdaQueryWrapper<Habit>()
                .eq(Habit::getUserId, 0L)
                .eq(Habit::getStatus, 1)
                .orderByAsc(Habit::getSort));
    }

    @Override
    public Habit createCustomHabit(Long userId, HabitDto dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("习惯名称不能为空");
        }
        Habit habit = new Habit();
        habit.setUserId(userId);
        habit.setName(dto.getName().trim());
        habit.setIcon(dto.getIcon() != null && !dto.getIcon().isBlank()
                ? dto.getIcon().trim() : "⭐");
        habit.setCategory(dto.getCategory() != null && !dto.getCategory().isBlank()
                ? dto.getCategory() : "other");
        habit.setStatus(1);
        habit.setSort(0);
        // ★ 用前端传入的目标天数，默认21天
        habit.setTargetDays(dto.getTargetDays() != null && dto.getTargetDays() > 0
                ? dto.getTargetDays() : 21);
        this.save(habit);
        log.info("[Habit] 用户 {} 创建习惯: {} id={}", userId, habit.getName(), habit.getId());
        return habit;
    }

    @Override
    public void deleteHabit(Long userId, Long habitId) {
        Habit habit = this.getById(habitId);
        if (habit == null) throw new IllegalArgumentException("习惯不存在");
        // ★ 用 Long.valueOf(0L).equals() 安全比较，避免 Long == long 的自动拆箱隐患
        if (Long.valueOf(0L).equals(habit.getUserId())) {
            throw new IllegalArgumentException("系统预设习惯不可删除");
        }
        if (!habit.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权限删除他人习惯");
        }
        this.removeById(habitId);
        log.info("[Habit] 用户 {} 删除习惯 id={} name={}", userId, habitId, habit.getName());
    }

    @Override
    public List<HabitProgressVo> getHabitProgress(Long userId) {
        List<Habit> habits = this.list(new LambdaQueryWrapper<Habit>()
                .eq(Habit::getUserId, userId)
                .eq(Habit::getStatus, 1));
        if (habits.isEmpty()) return List.of();

        // 一次批量查询所有打卡日志，避免 N+1
        // 查询范围取所有习惯中最大 targetDays（不超过 90）
        int maxTarget = habits.stream()
                .mapToInt(h -> h.getTargetDays() != null ? h.getTargetDays() : 21)
                .max().orElse(30);
        maxTarget = Math.min(maxTarget, 90);

        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(maxTarget - 1L);
        List<HabitLog> logs = habitLogService.getDoneLogsByDateRange(userId, start, today);
        Map<Long, List<HabitLog>> logsByHabit = logs.stream()
                .collect(Collectors.groupingBy(HabitLog::getHabitId));

        List<HabitProgressVo> result = new ArrayList<>(habits.size());
        for (Habit h : habits) {
            int targetDays = h.getTargetDays() != null ? h.getTargetDays() : 21;

            // 习惯统计起点：固定为 today - targetDays + 1
            // 含义："本目标周期开始日"，与 targetDays 一一对应，不受创建日期影响
            LocalDate habitStart = today.minusDays(targetDays - 1L);

            // 本周期内完成打卡的天数（分子）
            long doneDays = logsByHabit.getOrDefault(h.getId(), List.of()).stream()
                    .filter(l -> !l.getLogDate().isBefore(habitStart))
                    .count();

            // 完成率 = doneDays / targetDays（分母固定 = 目标天数，语义最清晰）
            int rate = (int) Math.min(100, Math.round(doneDays * 100.0 / targetDays));

            HabitProgressVo vo = new HabitProgressVo();
            vo.setHabitId(h.getId());
            vo.setIcon(h.getIcon());
            vo.setName(h.getName());
            vo.setTargetDays(targetDays);
            vo.setDoneDays((int) doneDays);
            vo.setRate(rate);
            result.add(vo);
        }
        return result;
    }

    // ── 读取 sys_config 中预设习惯最大数量 ──────────────────────────────────────

    /**
     * 从 sys_config 表读取 habit_preset_max 配置。
     * 找不到或解析失败时返回默认值 5。
     */
    private int getPresetMaxCount() {
        try {
            SysConfig cfg = sysConfigMapper.selectOne(
                    new LambdaQueryWrapper<SysConfig>()
                            .eq(SysConfig::getConfigKey, "habit_preset_max"));
            if (cfg != null && cfg.getConfigValue() != null) {
                return Math.max(1, Integer.parseInt(cfg.getConfigValue().trim()));
            }
        } catch (Exception e) {
            log.warn("[HabitInit] habit_preset_max 读取失败，使用默认值5: {}", e.getMessage());
        }
        return 5;
    }

    // ── 新用户初始化预设习惯 ──────────────────────────────────────────────────

    @Override
    public int initPresetsForNewUser(Long userId) {
        List<Habit> presets = getPresetHabits();
        if (presets.isEmpty()) {
            log.warn("[HabitInit] 未找到预设习惯，请先执行 habit_presets.sql");
            return 0;
        }

        // 幂等保护
        long existCount = this.count(new LambdaQueryWrapper<Habit>()
                .eq(Habit::getUserId, userId));
        if (existCount > 0) {
            log.info("[HabitInit] userId={} 已有习惯 {} 个，跳过初始化", userId, existCount);
            return 0;
        }

        // ★ 读取管理员配置的上限数量
        int maxCount = getPresetMaxCount();
        List<Habit> toInit = presets.size() > maxCount ? presets.subList(0, maxCount) : presets;

        List<Habit> userHabits = new ArrayList<>();
        for (Habit preset : toInit) {
            Habit h = new Habit();
            h.setUserId(userId);
            h.setName(preset.getName());
            h.setIcon(preset.getIcon());
            h.setCategory(preset.getCategory());
            h.setTargetDays(preset.getTargetDays());
            h.setStatus(1);
            h.setSort(preset.getSort());
            userHabits.add(h);
        }
        this.saveBatch(userHabits);
        log.info("[HabitInit] userId={} 初始化 {} 个预设习惯（上限={}）", userId, userHabits.size(), maxCount);
        return userHabits.size();
    }

    /**
     * 重置用户习惯：物理删除当前所有习惯及其打卡记录，按最新 sys_config 上限重新导入预设。
     */
    @Override
    public int resetPresetsForUser(Long userId) {
        // 1. 先删除该用户所有打卡记录（habit_log），避免残留脏数据
        habitLogService.remove(new LambdaQueryWrapper<HabitLog>()
                .eq(HabitLog::getUserId, userId));
        log.info("[HabitReset] userId={} 已删除所有打卡记录", userId);

        // 2. 再物理删除用户所有习惯
        this.remove(new LambdaQueryWrapper<Habit>()
                .eq(Habit::getUserId, userId));
        log.info("[HabitReset] userId={} 已删除所有习惯", userId);

        // 3. 按最新上限重新复制预设
        List<Habit> presets = getPresetHabits();
        if (presets.isEmpty()) return 0;

        int maxCount = getPresetMaxCount();
        List<Habit> toInit = presets.size() > maxCount ? presets.subList(0, maxCount) : presets;

        List<Habit> userHabits = new ArrayList<>();
        for (Habit preset : toInit) {
            Habit h = new Habit();
            h.setUserId(userId);
            h.setName(preset.getName());
            h.setIcon(preset.getIcon());
            h.setCategory(preset.getCategory());
            h.setTargetDays(preset.getTargetDays());
            h.setStatus(1);
            h.setSort(preset.getSort());
            userHabits.add(h);
        }
        this.saveBatch(userHabits);
        log.info("[HabitReset] userId={} 重置为 {} 个预设习惯（上限={}）", userId, userHabits.size(), maxCount);
        return userHabits.size();
    }

    // ── 习惯排序 ────────────────────────────────────────────────────────────────

    @Override
    public void reorderHabits(Long userId, List<Long> habitIds) {
        if (habitIds == null || habitIds.isEmpty()) return;

        // 批量更新 sort 字段，index 即新顺序（0-based）
        List<Habit> toUpdate = new ArrayList<>();
        for (int i = 0; i < habitIds.size(); i++) {
            Long habitId = habitIds.get(i);
            // 安全校验：只允许更新属于该用户的习惯
            Habit h = this.getOne(new LambdaQueryWrapper<Habit>()
                    .eq(Habit::getId,     habitId)
                    .eq(Habit::getUserId, userId));
            if (h == null) continue;   // 跳过不属于该用户的 id
            h.setSort(i);
            toUpdate.add(h);
        }
        if (!toUpdate.isEmpty()) {
            this.updateBatchById(toUpdate);
            log.info("[Habit] userId={} 更新排序 {} 条", userId, toUpdate.size());
        }
    }
}