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
 * 用户账号表 (T1)
 * 对应模块：账号认证 / 管理员【用户管理】模块
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID（主键） */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 登录用户名（唯一） */
    private String username;

    /** BCrypt 加密密码 */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 邮箱（唯一） */
    private String email;

    /** 角色：0-普通用户  1-管理员 */
    private Integer role;

    /** 状态：1-正常  0-禁用 */
    private Integer status;

    /** 连续登录失败次数 */
    private Integer loginFailCount;

    /** 账号锁定截止时间 */
    private LocalDateTime lockUntil;

    /** 最后登录时间 */
    private LocalDateTime lastLoginAt;

    /** 最后登录IP */
    private String lastLoginIp;

    /** 注册时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

