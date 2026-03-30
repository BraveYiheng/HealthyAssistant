package com.yiheng.healthyassistant.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yiheng.healthyassistant.entity.SysUser;
import com.yiheng.healthyassistant.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自定义用户详情服务
 *
 * 职责：根据用户名从数据库加载用户信息，供 Spring Security 使用
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    /**
     * 根据用户名加载用户详情
     *
     * @param username 用户名
     * @return UserDetails 用户详情对象（包含权限信息）
     * @throws UsernameNotFoundException 用户不存在时抛出
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 从数据库查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));

        if (user == null) {
            log.warn("[Security] loadUserByUsername: 用户不存在 username={}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 转换为 LoginUserDetails（包含权限信息）
        log.debug("[Security] 加载用户 username={} role={}", username, user.getRole());
        return new LoginUserDetails(user);
    }
}

