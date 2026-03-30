package com.yiheng.healthyassistant.security;

import com.yiheng.healthyassistant.entity.SysUser;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security 用户详情封装
 *
 * 职责：
 * 1. 实现 UserDetails 接口，符合 Spring Security 的规范
 * 2. 封装从数据库查询出来的 SysUser 对象
 * 3. 提供用户的权限列表和账户状态等信息
 * 4. 在 JWT 验证中被用作认证信息的载体
 *
 * 与 JwtPayload 的区别：
 * - JwtPayload：Token 中的数据（轻量级，仅包含基本信息）
 * - LoginUserDetails：数据库中的完整用户信息（包含密码、状态、权限等）
 *
 * @author 梁毅恒
 */
@Getter
public class LoginUserDetails implements UserDetails {

    // ============ 来自数据库的用户基本信息 ============
    /** 用户 ID */
    private final Long id;

    /** 用户名 */
    private final String username;

    /** 邮箱 */
    private final String email;

    /** 加密后的密码（来自数据库） */
    private final String password;

    /** 用户角色（1:管理员，其他:普通用户） */
    private final Integer role;

    // ============ 来自数据库的账户状态信息 ============
    /** 用户账户状态（1:启用，0:禁用） */
    private final Integer status;

    /** 用户权限列表（根据 role 计算得出） */
    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * 构造方法：从数据库的 SysUser 对象转换为 LoginUserDetails
     *
     * 转换逻辑：
     * 1. 复制用户的基本信息（id, username, password, email, role, status）
     * 2. 根据 role 计算权限列表
     *    - role == 1 时 → ROLE_ADMIN（管理员权限）
     *    - role != 1 时 → ROLE_USER（普通用户权限）
     *
     * @param user 来自数据库的系统用户对象
     */
    public LoginUserDetails(SysUser user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.role = user.getRole();
        this.status = user.getStatus();
        this.email = user.getEmail();

        // 根据角色设置权限
        String roleCode = (role != null && role == 1) ? "ROLE_ADMIN" : "ROLE_USER";
        this.authorities = List.of(new SimpleGrantedAuthority(roleCode));
    }

    // ============ UserDetails 接口实现方法 ============

    /**
     * 获取权限列表
     * Spring Security 会检查此列表来做授权检查
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    /**
     * 账户是否未过期（当前系统未实现过期机制，总是返回 true）
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 账户是否未被锁定
     * 根据 status 判断：status == 1 表示正常（未锁定）
     */
    @Override
    public boolean isAccountNonLocked() {
        return status == null || status == 1;
    }

    /**
     * 凭证（密码）是否未过期（当前系统未实现凭证过期机制，总是返回 true）
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 账户是否启用
     * 根据 status 判断：status == 1 表示启用
     */
    @Override
    public boolean isEnabled() {
        return status == null || status == 1;
    }
}

