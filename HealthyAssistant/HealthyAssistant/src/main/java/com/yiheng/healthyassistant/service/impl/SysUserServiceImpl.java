package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.common.Constants;
import com.yiheng.healthyassistant.entity.SysLog;
import com.yiheng.healthyassistant.entity.SysUser;
import com.yiheng.healthyassistant.event.UserRegisteredEvent;
import com.yiheng.healthyassistant.exception.BusinessException;
import com.yiheng.healthyassistant.mapper.SysUserMapper;
import com.yiheng.healthyassistant.service.ISysLogService;
import com.yiheng.healthyassistant.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final ISysLogService sysLogService;

    /**
     * 用户注册
     *
     * 注册逻辑：
     * 1. 检查用户名是否已存在，存在则抛出异常
     * 2. 使用 PasswordEncoder 加密密码
     * 3. 设置默认角色和状态
     * 4. 记录创建和更新时间，保存用户信息到数据库
     *
     * @param user 新用户信息对象（包含 username 和 password）
     * @return true 表示注册成功，false 表示注册失败
     * @throws BusinessException 当用户名已存在时抛出异常（错误码：400）
     */
    @Override
    public boolean registerUser(SysUser user) {
        // 1. 查询数据库中是否存在相同的用户名
        long count = this.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername()));

        // 2. 如果用户名已存在，抛出异常
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        // 如果邮箱已存在，抛出异常
        if (user.getEmail() != null && this.getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, user.getEmail())) != null) {
            throw new BusinessException(400, "邮箱已存在");
        }

        // 3. 对用户输入的明文密码进行加密处理（使用 BCrypt 等算法）
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 4. 设置默认角色（普通用户）
        if (user.getRole() == null) {
            user.setRole(Constants.ROLE_USER);
        }

        // 5. 设置默认账号状态（正常/启用）
        if (user.getStatus() == null) {
            user.setStatus(Constants.USER_STATUS_ACTIVE);
        }

        // 6. 记录账号创建时间
        user.setCreatedAt(LocalDateTime.now());

        // 7. 记录账号最后更新时间
        user.setUpdatedAt(LocalDateTime.now());

        // 8. 保存用户信息到数据库
        boolean saved = this.save(user);

        // 9. ★ 注册成功后发布事件，异步为新用户初始化预设习惯
        if (saved) {
            eventPublisher.publishEvent(new UserRegisteredEvent(this, user.getId()));
            log.info("[Register] 用户注册成功，已触发预设习惯初始化 userId={} username={}", user.getId(), user.getUsername());
        }

        return saved;
    }

    /**
     * 用户登录验证
     *
     * 验证逻辑：
     * 1. 检查用户名是否存在，不存在则返回 400 错误
     * 2. 检查账号是否被禁用，若被禁用则返回 403 错误
     * 3. 验证密码是否正确，错误则计数+1并返回 401 错误
     * 4. 验证通过后，重置登录失败计数和锁定时间，更新最后登录时间
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @return 验证通过的用户对象
     * @throws BusinessException 当验证失败时抛出业务异常
     */
    @Override
    public SysUser loginUser(String username, String password) {
        // 1. 从数据库中查询用户名对应的用户
        SysUser user = this.getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));

        // 2. 检查用户是否存在，不存在则抛出异常（错误码：400）
        if (user == null) {
            throw new BusinessException(400, "用户不存在");
        }

        // 3. 检查用户账号是否被禁用，已禁用则抛出异常（错误码：403）
        if (Constants.USER_STATUS_DISABLED.equals(user.getStatus())) {
            writeLoginFailLog(user.getId(), username, "账号已被禁用");
            throw new BusinessException(403, "账号已被禁用");
        }

        // 4. 使用 PasswordEncoder 验证密码是否正确（对比加密后的密码）
        if (!passwordEncoder.matches(password, user.getPassword())) {
            // 密码错误：记录登录失败次数，用于后续的账号锁定策略
            Integer failCount = user.getLoginFailCount() == null ? 0 : user.getLoginFailCount();
            user.setLoginFailCount(failCount + 1);
            user.setUpdatedAt(LocalDateTime.now());
            this.updateById(user);
            // ★ 写入 login_fail 日志，供管理员监控面板统计
            writeLoginFailLog(user.getId(), username, "密码错误，累计失败 " + (failCount + 1) + " 次");
            // 抛出异常，错误码 401（未授权）
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 5. 登录验证成功，重置登录失败相关字段
        user.setLoginFailCount(0);          // 重置登录失败计数
        user.setLockUntil(null);            // 清除账号锁定时间（如有）
        user.setLastLoginAt(LocalDateTime.now()); // 记录本次登录时间
        this.updateById(user);

        // 6. 返回验证通过的用户对象（后续用于生成 JWT Token）
        return user;
    }


    /** 写登录失败日志（不影响主流程） */
    private void writeLoginFailLog(Long userId, String username, String reason) {
        try {
            SysLog sl = new SysLog();
            sl.setUserId(userId);
            sl.setLogType("login_fail");
            sl.setContent("用户 " + username + " 登录失败：" + reason);
            sl.setUri("/v1/users/login");
            sl.setStatus(0);
            sl.setCreatedAt(LocalDateTime.now());
            sysLogService.recordLog(sl);
        } catch (Exception e) {
            log.warn("[LoginLog] login_fail 日志写入失败: {}", e.getMessage());
        }
    }

    @Override
    public boolean resetPassword(Long targetUserId, String newPassword) {
        SysUser user = this.getById(targetUserId);
        if (user == null) {
            throw new BusinessException(400, "用户不存在");
        }
        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 6) {
            throw new BusinessException(400, "新密码不能少于6位");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setLoginFailCount(0);   // 同时清除登录失败次数
        user.setLockUntil(null);     // 解除锁定
        user.setUpdatedAt(LocalDateTime.now());
        boolean ok = this.updateById(user);
        log.info("[Admin] 重置用户密码 targetUserId={} success={}", targetUserId, ok);
        return ok;
    }

    @Override
    public boolean updateUser(SysUser user) {
        // 1. 查询数据库中的原始用户
        SysUser existing = this.getById(user.getId());
        if (existing == null) {
            throw new BusinessException(400, "用户不存在");
        }
        // 2. 只更新允许修改的字段：昵称、邮箱
        if (user.getNickname() != null) {
            existing.setNickname(user.getNickname());
        }
        if (user.getEmail() != null) {
            // 检查邮箱是否被其他账号占用
            SysUser emailOwner = this.getOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getEmail, user.getEmail()));
            if (emailOwner != null && !emailOwner.getId().equals(existing.getId())) {
                throw new BusinessException(400, "邮箱已被使用");
            }
            existing.setEmail(user.getEmail());
        }

        // 3. 密码非空才更新，且必须重新加密
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // 4. 更新时间
        existing.setUpdatedAt(LocalDateTime.now());

        return this.updateById(existing);

    }
}