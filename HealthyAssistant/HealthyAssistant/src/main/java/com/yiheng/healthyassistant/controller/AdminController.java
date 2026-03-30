package com.yiheng.healthyassistant.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.entity.SysConfig;
import com.yiheng.healthyassistant.entity.SysLog;
import com.yiheng.healthyassistant.entity.SysUser;
import com.yiheng.healthyassistant.exception.BusinessException;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.ISysConfigService;
import com.yiheng.healthyassistant.service.ISysLogService;
import com.yiheng.healthyassistant.service.ISysUserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员 API
 * 所有接口均挂在 /v1/admin/**，SecurityConfig 已配置需要 ROLE_ADMIN 才可访问。
 *
 * 功能模块：
 *   1. 用户管理  —— 查询列表、审计禁用、重置角色权限
 *   2. 系统配置  —— AI Prompt 调优、预设库维护、系统参数设置
 *   3. 数据监控  —— API 调用监控、用户活跃度统计、异常登录拦截、性能指标
 *
 * @author 梁毅恒
 */
@Slf4j
@RestController
@RequestMapping("/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ISysUserService   sysUserService;
    private final ISysConfigService sysConfigService;
    private final ISysLogService    sysLogService;

    // ══════════════════════════════════════════════════════════════════
    //  一、用户管理
    // ══════════════════════════════════════════════════════════════════

    /**
     * 用户列表查询（支持关键字过滤）
     * GET /v1/admin/users?keyword=xxx
     */
    @GetMapping("/users")
    public ApiResponse<List<UserInfoVo>> listUsers(
            @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .orderByDesc(SysUser::getCreatedAt);

        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                    .like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getNickname, keyword)
                    .or().like(SysUser::getEmail, keyword));
        }

        List<UserInfoVo> vos = sysUserService.list(wrapper)
                .stream().map(UserInfoVo::from).collect(Collectors.toList());

        log.info("[Admin] 管理员 {} 查询用户列表，共 {} 条",
                SecurityUtil.getCurrentUserId(), vos.size());
        return ApiResponse.success(vos);
    }

    /**
     * 账号审计禁用 / 启用
     * PUT /v1/admin/users/{id}/status
     * body: { "status": 0 }  → 禁用；{ "status": 1 } → 启用
     */
    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest req) {

        SysUser user = getUser(id);
        Long adminId = SecurityUtil.getCurrentUserId();

        if (id.equals(adminId)) {
            throw new BusinessException(400, "不能修改自己的账号状态");
        }
        if (req.getStatus() == null || (req.getStatus() != 0 && req.getStatus() != 1)) {
            throw new BusinessException(400, "status 参数非法，只能为 0 或 1");
        }

        user.setStatus(req.getStatus());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserService.updateById(user);

        String action = req.getStatus() == 1 ? "启用" : "禁用";
        log.info("[Admin] 管理员 {} {} 用户 id={} username={}", adminId, action, id, user.getUsername());

        writeLog(adminId, "operation",
                "管理员 " + action + " 用户：" + user.getUsername(),
                "/v1/admin/users/" + id + "/status", 1);

        return ApiResponse.success(null);
    }

    /**
     * 重置操作权限（修改用户角色）
     * PUT /v1/admin/users/{id}/role
     * body: { "role": 0 } → 普通用户；{ "role": 1 } → 管理员
     */
    @PutMapping("/users/{id}/role")
    public ApiResponse<Void> updateUserRole(
            @PathVariable Long id,
            @RequestBody RoleRequest req) {

        SysUser user = getUser(id);
        Long adminId = SecurityUtil.getCurrentUserId();

        if (id.equals(adminId)) {
            throw new BusinessException(400, "不能修改自己的角色");
        }
        if (req.getRole() == null || (req.getRole() != 0 && req.getRole() != 1)) {
            throw new BusinessException(400, "role 参数非法，只能为 0 或 1");
        }

        user.setRole(req.getRole());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserService.updateById(user);

        log.info("[Admin] 管理员 {} 修改 userId={} 角色为 {}", adminId, id, req.getRole());
        writeLog(adminId, "operation",
                "管理员修改用户角色：" + user.getUsername() + " → role=" + req.getRole(),
                "/v1/admin/users/" + id + "/role", 1);

        return ApiResponse.success(null);
    }
    /**
     * 重置用户密码
     * PUT /v1/admin/users/{id}/password
     * body: { "newPassword": "新密码" }
     */
    @PutMapping("/users/{id}/password")
    public ApiResponse<Void> resetUserPassword(
            @PathVariable Long id,
            @RequestBody PasswordResetRequest req) {

        Long adminId = SecurityUtil.getCurrentUserId();

        if (req.getNewPassword() == null || req.getNewPassword().length() < 6) {
            throw new BusinessException(400, "新密码不能少于6位");
        }

        sysUserService.resetPassword(id, req.getNewPassword());

        log.info("[Admin] 管理员 {} 重置 userId={} 的密码", adminId, id);
        writeLog(adminId, "operation",
                "管理员重置用户密码 userId=" + id,
                "/v1/admin/users/" + id + "/password", 1);

        return ApiResponse.success(null);
    }

    // 同时在 AdminController 内部类区域新增：
    @Data
    public static class PasswordResetRequest {
        /** 新密码（明文，后端 BCrypt 加密） */
        private String newPassword;
    }

    // ══════════════════════════════════════════════════════════════════
    //  二、系统配置
    // ══════════════════════════════════════════════════════════════════

    /**
     * 获取所有系统配置项
     * GET /v1/admin/config
     */
    @GetMapping("/config")
    public ApiResponse<List<SysConfig>> listConfigs() {
        // 按主键升序保持固定顺序，便于前端展示
        List<SysConfig> list = sysConfigService.list(
                new LambdaQueryWrapper<SysConfig>().orderByAsc(SysConfig::getId));
        return ApiResponse.success(list);
    }

    /**
     * 更新配置项（AI Prompt 调优 / 预设库维护 / 系统参数设置）
     * PUT /v1/admin/config/{key}
     * body: { "configValue": "新内容", "description": "说明（可选）" }
     */
    @PutMapping("/config/{key}")
    public ApiResponse<Void> updateConfig(
            @PathVariable String key,
            @RequestBody ConfigUpdateRequest req) {

        SysConfig config = sysConfigService.getOne(
                new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
        if (config == null) {
            throw new BusinessException(404, "配置项不存在: " + key);
        }
        if (req.getConfigValue() == null || req.getConfigValue().isBlank()) {
            throw new BusinessException(400, "配置值不能为空");
        }

        Long adminId = SecurityUtil.getCurrentUserId();
        config.setConfigValue(req.getConfigValue().trim());
        if (req.getDescription() != null && !req.getDescription().isBlank()) {
            config.setDescription(req.getDescription().trim());
        }
        config.setUpdatedBy(adminId);
        config.setUpdatedAt(LocalDateTime.now());
        sysConfigService.updateById(config);

        log.info("[Admin] 管理员 {} 更新配置 key={}", adminId, key);
        writeLog(adminId, "operation",
                "管理员更新系统配置：" + key,
                "/v1/admin/config/" + key, 1);

        return ApiResponse.success(null);
    }

    // ══════════════════════════════════════════════════════════════════
    //  三、数据监控
    // ══════════════════════════════════════════════════════════════════

    /**
     * 监控概览（用户活跃度统计 + 系统性能指标）
     * GET /v1/admin/monitor
     */
    @GetMapping("/monitor")
    public ApiResponse<MonitorVo> getMonitor() {

        LocalDateTime dayAgo  = LocalDateTime.now().minusDays(1);
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);

        MonitorVo vo = new MonitorVo();

        // ── 用户统计 ──────────────────────────────────────────
        vo.setTotalUsers((int) sysUserService.count());
        vo.setActiveUsers((int) sysUserService.count(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, 1)));
        vo.setDisabledUsers(vo.getTotalUsers() - vo.getActiveUsers());
        vo.setAdminCount((int) sysUserService.count(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 1)));
        vo.setNewUsersWeek((int) sysUserService.count(
                new LambdaQueryWrapper<SysUser>().ge(SysUser::getCreatedAt, weekAgo)));

        // ── API 调用监控 ──────────────────────────────────────
        vo.setApiCallsToday((int) sysLogService.count(
                new LambdaQueryWrapper<SysLog>()
                        .eq(SysLog::getLogType, "api_call")
                        .ge(SysLog::getCreatedAt, dayAgo)));

        // ── 异常登录拦截 ──────────────────────────────────────
        vo.setLoginFailsToday((int) sysLogService.count(
                new LambdaQueryWrapper<SysLog>()
                        .eq(SysLog::getLogType, "login_fail")
                        .ge(SysLog::getCreatedAt, dayAgo)));

        // ── 系统性能指标 ──────────────────────────────────────
        Map<String, Object> metrics = sysLogService.getSystemMetrics();
        vo.setFailRate((String) metrics.getOrDefault("failRate", "0%"));
        vo.setAvgResponseMs((String) metrics.getOrDefault("avgResponseMs", "0"));

        // 近30天各日志类型分布（用于图表）
        List<SysLog> logs30 = sysLogService.list(
                new LambdaQueryWrapper<SysLog>()
                        .ge(SysLog::getCreatedAt, LocalDateTime.now().minusDays(30))
                        .select(SysLog::getLogType));
        Map<String, Long> typeStats = logs30.stream()
                .collect(Collectors.groupingBy(SysLog::getLogType, Collectors.counting()));
        vo.setLogTypeStats(typeStats);

        vo.setTotalLogs((int) sysLogService.count());

        return ApiResponse.success(vo);
    }

    /**
     * 查询系统日志（API 调用链监控 + 异常登录记录）
     * GET /v1/admin/logs?logType=login_fail&limit=100
     */
    @GetMapping("/logs")
    public ApiResponse<List<SysLog>> getLogs(
            @RequestParam(required = false) String logType,
            @RequestParam(defaultValue = "100") int limit) {

        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<SysLog>()
                .orderByDesc(SysLog::getCreatedAt)
                .last("LIMIT " + Math.min(limit, 500));

        if (logType != null && !logType.isBlank()) {
            wrapper.eq(SysLog::getLogType, logType);
        }
        return ApiResponse.success(sysLogService.list(wrapper));
    }

    /**
     * DELETE /v1/admin/logs/all — 清除全部日志
     */
    @DeleteMapping("/logs/all")
    public ApiResponse<Void> clearAllLogs() {
        sysLogService.remove(null);
        log.info("[Admin] 清除全部日志");
        return ApiResponse.success(null);
    }

    /**
     * DELETE /v1/admin/logs/today — 清除当天日志
     */
    @DeleteMapping("/logs/today")
    public ApiResponse<Void> clearTodayLogs() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        sysLogService.remove(new LambdaQueryWrapper<SysLog>()
                .ge(SysLog::getCreatedAt, startOfDay));
        log.info("[Admin] 清除今日日志");
        return ApiResponse.success(null);
    }
    //  私有工具
    // ══════════════════════════════════════════════════════════════════

    private SysUser getUser(Long id) {
        SysUser user = sysUserService.getById(id);
        if (user == null) throw new BusinessException(404, "用户不存在");
        return user;
    }

    private void writeLog(Long userId, String logType, String content, String uri, int status) {
        try {
            SysLog sl = new SysLog();
            sl.setUserId(userId);
            sl.setLogType(logType);
            sl.setContent(content);
            sl.setUri(uri);
            sl.setStatus(status);
            sl.setCreatedAt(LocalDateTime.now());
            sysLogService.recordLog(sl);
        } catch (Exception e) {
            log.warn("[AdminLog] 操作日志写入失败: {}", e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  VO / Request 内部类
    // ══════════════════════════════════════════════════════════════════

    /** 用户信息 VO（脱敏，不含密码） */
    @Data
    public static class UserInfoVo {
        private Long          id;
        private String        username;
        private String        nickname;
        private String        email;
        private Integer       role;
        private Integer       status;
        private Integer       loginFailCount;
        private LocalDateTime lastLoginAt;
        private LocalDateTime createdAt;

        public static UserInfoVo from(SysUser u) {
            UserInfoVo vo = new UserInfoVo();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setNickname(u.getNickname());
            vo.setEmail(u.getEmail());
            vo.setRole(u.getRole());
            vo.setStatus(u.getStatus());
            vo.setLoginFailCount(u.getLoginFailCount());
            vo.setLastLoginAt(u.getLastLoginAt());
            vo.setCreatedAt(u.getCreatedAt());
            return vo;
        }
    }

    @Data
    public static class StatusRequest {
        /** 1 = 启用，0 = 禁用 */
        private Integer status;
    }

    @Data
    public static class RoleRequest {
        /** 0 = 普通用户，1 = 管理员 */
        private Integer role;
    }

    @Data
    public static class ConfigUpdateRequest {
        private String configValue;
        private String description;
    }

    @Data
    public static class MonitorVo {
        // 用户统计
        private int                 totalUsers;
        private int                 activeUsers;
        private int                 disabledUsers;
        private int                 adminCount;
        private int                 newUsersWeek;
        // 日志 / API 监控
        private int                 totalLogs;
        private int                 apiCallsToday;
        private int                 loginFailsToday;
        // 性能指标
        private String              failRate;
        private String              avgResponseMs;
        // 日志类型分布（图表数据）
        private Map<String, Long>   logTypeStats;
    }
}