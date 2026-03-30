package com.yiheng.healthyassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 习惯定义表 (T6)
 * 对应模块：【习惯管理】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, user_id, name, icon, category, target_days, status, sort, created_at
 *  其中 user_id=0 表示系统预设习惯
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("habit")
public class Habit implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户ID（0=系统预设）user_id */
    private Long userId;

    /** 习惯名称（name） */
    private String name;

    /** 图标 Emoji（icon） */
    private String icon;

    /** 分类：diet / exercise / sleep / mental / other（category） */
    private String category;

    /** 目标坚持天数（target_days） */
    private Integer targetDays;

    /** 状态：1-启用  0-停用（status） */
    private Integer status;

    /** 排序权重（sort） */
    private Integer sort;

    /** 创建时间（created_at） */
    private LocalDateTime createdAt;
}

