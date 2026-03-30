package com.yiheng.healthyassistant.common;

/**
 * 系统常量定义
 *
 * @author 梁毅恒
 */
public class Constants {

    /** 用户角色：普通用户 */
    public static final Integer ROLE_USER = 0;

    /** 用户角色：管理员 */
    public static final Integer ROLE_ADMIN = 1;

    /** 用户状态：正常 */
    public static final Integer USER_STATUS_ACTIVE = 1;

    /** 用户状态：禁用 */
    public static final Integer USER_STATUS_DISABLED = 0;

    /** 习惯状态：进行中 */
    public static final Integer HABIT_STATUS_ONGOING = 1;

    /** 习惯状态：已完成 */
    public static final Integer HABIT_STATUS_COMPLETED = 0;

    /** 习惯状态：已放弃 */
    public static final Integer HABIT_STATUS_ABANDONED = -1;

    /** 习惯类型：预设 */
    public static final Integer HABIT_TYPE_PRESET = 0;

    /** 习惯类型：自定义 */
    public static final Integer HABIT_TYPE_CUSTOM = 1;

    /** 活动水平：久坐 */
    public static final String ACTIVITY_SEDENTARY = "sedentary";

    /** 活动水平：轻度 */
    public static final String ACTIVITY_LIGHT = "light";

    /** 活动水平：中度 */
    public static final String ACTIVITY_MODERATE = "moderate";

    /** 活动水平：高度 */
    public static final String ACTIVITY_ACTIVE = "active";

    /** 健康目标：减肥 */
    public static final String HEALTH_GOAL_LOSE_WEIGHT = "lose_weight";

    /** 健康目标：维持 */
    public static final String HEALTH_GOAL_MAINTAIN = "maintain";

    /** 健康目标：增肌 */
    public static final String HEALTH_GOAL_GAIN_MUSCLE = "gain_muscle";

    /** 健康目标：提升体能 */
    public static final String HEALTH_GOAL_IMPROVE_FITNESS = "improve_fitness";

    /** 性别：保密 */
    public static final Integer GENDER_SECRET = 0;

    /** 性别：男 */
    public static final Integer GENDER_MALE = 1;

    /** 性别：女 */
    public static final Integer GENDER_FEMALE = 2;

    /** Redis 键前缀 */
    public static final String REDIS_USER_PREFIX = "user:";
    public static final String REDIS_HEALTH_PROFILE_PREFIX = "health_profile:";
    public static final String REDIS_CONFIG_PREFIX = "sys_config:";
}

