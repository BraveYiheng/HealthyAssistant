package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.dto.HabitDto;
import com.yiheng.healthyassistant.entity.Habit;
import com.yiheng.healthyassistant.vo.habit.HabitProgressVo;
import com.yiheng.healthyassistant.vo.habit.HabitWithStatusVo;

import java.util.List;

/**
 * 习惯定义服务
 *
 * @author 梁毅恒
 */
public interface IHabitService extends IService<Habit> {

    /** 获取用户习惯列表（含今日状态 + 连续天数 + 完成率）GET /v1/habit/list */
    List<HabitWithStatusVo> getUserHabitsWithStatus(Long userId);

    /** 获取系统预设习惯（user_id=0）GET /v1/habit/presets */
    List<Habit> getPresetHabits();

    /** 创建自定义习惯 POST /v1/habit */
    Habit createCustomHabit(Long userId, HabitDto dto);

    /** 删除习惯，校验越权和预设保护 DELETE /v1/habit/{id} */
    void deleteHabit(Long userId, Long habitId);

    /** 各习惯近目标天数完成进度 GET /v1/habit/progress */
    List<HabitProgressVo> getHabitProgress(Long userId);

    /**
     * 为新用户初始化系统预设习惯（注册时自动调用）
     * 将 user_id=0 的预设复制到新用户名下
     *
     * @param userId 新注册用户的 ID
     * @return 实际初始化的习惯数量
     */
    int initPresetsForNewUser(Long userId);
    int resetPresetsForUser(Long userId);

    /**
     * 保存习惯排序（PUT /v1/habit/reorder）
     * 按传入的 ID 顺序更新各习惯的 sort 字段
     *
     * @param userId   当前用户（校验归属）
     * @param habitIds 按新顺序排列的习惯 ID 列表
     */
    void reorderHabits(Long userId, List<Long> habitIds);
}