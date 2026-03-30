package com.yiheng.healthyassistant.event;

import org.springframework.context.ApplicationEvent;

/**
 * 新用户注册成功事件
 * 由 UserService 在注册完成后发布，由 HabitInitListener 监听并初始化预设习惯
 *
 * @author 梁毅恒
 */
public class UserRegisteredEvent extends ApplicationEvent {

    private final Long userId;

    public UserRegisteredEvent(Object source, Long userId) {
        super(source);
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}