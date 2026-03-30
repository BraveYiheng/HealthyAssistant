package com.yiheng.healthyassistant.event;

import com.yiheng.healthyassistant.service.IHabitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 新用户注册事件监听器
 * 监听 UserRegisteredEvent，异步为新用户初始化系统预设习惯
 *
 * @author 梁毅恒
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HabitInitListener {

    private final IHabitService habitService;

    /**
     * 异步初始化预设习惯，不影响注册响应速度
     * @Async 需在启动类加 @EnableAsync
     */
    @Async
    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        Long userId = event.getUserId();
        log.info("[HabitInit] 新用户注册，初始化预设习惯 userId={}", userId);
        try {
            int count = habitService.initPresetsForNewUser(userId);
            log.info("[HabitInit] 初始化完成 userId={} count={}", userId, count);
        } catch (Exception e) {
            log.error("[HabitInit] 初始化失败 userId={} err={}", userId, e.getMessage(), e);
            // 初始化失败不影响注册，用户可以手动添加习惯
        }
    }
}