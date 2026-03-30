package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.entity.SysUser;

/**
 * 用户服务接口
 * 对应模块：账号认证 / 管理员【用户管理】
 *
 * @author 梁毅恒
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 用户注册
     */
    boolean registerUser(SysUser user);

    /**
     * 用户登录
     */
    SysUser loginUser(String username, String password);

    /**
     * 禁用/启用用户账号
     */
    boolean updateUser(SysUser user);


    boolean resetPassword(Long targetUserId, String newPassword);
}

