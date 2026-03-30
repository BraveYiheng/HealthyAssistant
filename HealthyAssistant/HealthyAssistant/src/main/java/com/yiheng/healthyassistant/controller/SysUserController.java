package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.entity.SysUser;
import com.yiheng.healthyassistant.security.JwtTokenUtil;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.ISysUserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户认证和管理 API
 * 对应模块：账号认证 / 【用户管理】
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class SysUserController {

    private final ISysUserService sysUserService;
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * 用户注册接口
     *
     * 功能说明：
     * 1. 接收用户的注册信息（用户名和密码）
     * 2. 调用服务层进行注册验证和处理
     * 3. 返回注册结果
     *
     * @param user 用户信息（JSON 格式，包含 username 和 password）
     * @return 注册成功返回 true，失败时后端会抛出异常并由全局异常处理器返回错误信息
     */
    @PostMapping("/register")
    public ApiResponse<Boolean> register(@RequestBody SysUser user) {
        // 调用服务层执行注册逻辑
        boolean success = sysUserService.registerUser(user);
        // 返回注册成功的响应
        return ApiResponse.success(success);
    }

    /**
     * 用户登录接口
     *
     * 功能说明：
     * 1. 接收用户的登录信息（用户名和密码）
     * 2. 调用服务层进行身份验证
     * 3. 验证成功后，生成 JWT Token
     * 4. 返回 Token 和用户基本信息
     *
     * 错误处理：
     * - 用户不存在：400 错误，消息："用户不存在"
     * - 账号被禁用：403 错误，消息："账号已被禁用"
     * - 密码错误：401 错误，消息："用户名或密码错误"
     *
     * @param loginReq 登录请求体（包含 username 和 password）
     * @return 登录成功返回包含 token 和用户信息的响应，失败时由全局异常处理器返回错误信息
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest loginReq) {
        // 1. 从请求体中获取用户名和密码
        String username = loginReq.getUsername();
        String password = loginReq.getPassword();

        // 2. 调用服务层进行登录验证
        SysUser user = sysUserService.loginUser(username, password);

        // 3. 验证通过，生成 JWT Token（用于后续的认证请求）
        String token = jwtTokenUtil.generateToken(user);
          System.out.println("生成token:"+token);

        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setEmail(user.getEmail());
        resp.setNickname(user.getNickname());
        resp.setRole(user.getRole());

        // 5. 返回登录成功的响应
        return ApiResponse.success(resp);
    }

    /**
     * 获取当前用户信息接口
     *
     * 功能说明：
     * 1. 从 SecurityContext 中获取当前登录���户的 ID
     * 2. 根据用户 ID 查询用户详细信息
     * 3. 返回用户信息（此接口需要有效的 JWT Token）
     *
     * @return 当前用户的详细信息
     */
    @GetMapping("/profile")
    public ApiResponse<SysUser> getUserProfile() {
        // 1. 获取当前登录用户的 ID（从 JWT Token 中提取）
        Long userId = SecurityUtil.getCurrentUserId();

        // 2. 验证用户是否已登录
        if (userId == null) {
            return ApiResponse.fail(401, "用户未登录");
        }

        // 3. 根据用户 ID 查询用户信息
        SysUser user = sysUserService.getById(userId);

        // 4. 返回用户信息
        return ApiResponse.success(user);
    }

    /**
     * 更新当前用户信息接口
     *
     * 功能说明：
     * 1. 从 SecurityContext 中获取当前登录用户的 ID
     * 2. 将请求体中的信息绑定到当前用户
     * 3. 调用服务层更新用户信息
     * 4. 返回更新结果（此接口需要有效的 JWT Token）
     *
     * @param user 包含要更新的用户信息（JSON 格式）
     * @return 更新成功返回 true，失败返回 false
     */
    @PutMapping("/profile")
    public ApiResponse<Boolean> updateUserProfile(@RequestBody SysUser user) {

//      调用服务层执行更新操作
        return ApiResponse.success(sysUserService.updateUser(user));
    }

    /**
     * 登录请求体
     *
     * 用于接收前端登录页面提交的数据
     * 包含用户名和密码（明文，应使用 HTTPS 加密传输）
     */
    @Data
    public static class LoginRequest {
        /** 用户名 */
        private String username;

        /** 密码（明文） */
        private String password;
    }

    /**
     * 登录响应体
     *
     * 用于返回给前端的登录结果信息
     * 包含 JWT Token 和用户的基本信息
     */
    @Data
    public static class LoginResponse {
        /** JWT Token（用于后续的身份认证，有效期通常为 24 小时） */
        private String token;

        /** 用户 ID */
        private Long userId;

        /** 用户名 */
        private String username;

        /** 昵称 */
        private String nickname;

        /** 邮箱 */
        private String email;

        /** 用户角色（1:普通用户，2:管理员等） */
        private Integer role;
    }
}

