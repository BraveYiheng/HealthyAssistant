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
 * 系统配置表 (T9)
 * 对应模块：【系统配置】模块
 * 对照数据库设计_对应架构图.sql：
 *  id, config_key, config_value, description, updated_by, updated_at
 *  具体的 AI Prompt / 预设习惯等通过不同 config_key 管理
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_config")
public class SysConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 配置键名 */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 配置说明（description） */
    private String description;

    /** 最后修改人（管理员ID）（updated_by） */
    private Long updatedBy;

    /** 最后更新时间（updated_at） */
    private LocalDateTime updatedAt;
}

