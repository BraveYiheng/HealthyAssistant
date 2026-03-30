package com.yiheng.healthyassistant.aspect;

import com.yiheng.healthyassistant.entity.SysLog;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.ISysLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * API 调用日志切面
 *
 * 职责：自动拦截所有 Controller 方法，记录 api_call 类型日志到 sys_log 表。
 * 排除登录 / 注册接口（这两个不需要身份，且失败场景由 SysUserServiceImpl 单独记录）。
 *
 * 数据监控面板的"今日 API 调用"即统计本表中 log_type='api_call' 的记录数。
 *
 * @author 梁毅恒
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ApiCallLogAspect {

    private final ISysLogService sysLogService;

    /**
     * 拦截所有 Controller 层方法（execution 表达式覆盖 controller 包下所有公共方法）
     * 排除登录 / 注册接口，避免重复计数（这两个接口已在 SysUserServiceImpl 中处理失败日志）
     */
    @Around("execution(public * com.yiheng.healthyassistant.controller.*Controller.*(..))" +
            " && !execution(public * com.yiheng.healthyassistant.controller.SysUserController.login(..))" +
            " && !execution(public * com.yiheng.healthyassistant.controller.SysUserController.register(..))")
    public Object logApiCall(ProceedingJoinPoint pjp) throws Throwable {
        long startMs = System.currentTimeMillis();
        int  status  = 1;   // 默认成功

        try {
            Object result = pjp.proceed();
            return result;
        } catch (Throwable t) {
            status = 0;     // 抛异常 → 失败
            throw t;
        } finally {
            long costMs = System.currentTimeMillis() - startMs;
            writeLog(pjp, (int) costMs, status);
        }
    }

    private void writeLog(ProceedingJoinPoint pjp, int costMs, int status) {
        try {
            // 获取请求 URI（可能为 null，如单元测试环境）
            String uri  = null;
            String ip   = null;
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                uri = req.getRequestURI();
                ip  = getClientIp(req);
            }

            // 从 SecurityContext 获取当前用户 id（未认证接口为 null）
            Long userId = null;
            try { userId = SecurityUtil.getCurrentUserId(); } catch (Exception ignore) {}

            String methodName = pjp.getSignature().toShortString();

            SysLog sl = new SysLog();
            sl.setUserId(userId);
            sl.setLogType("api_call");
            sl.setContent("API调用：" + methodName);
            sl.setUri(uri);
            sl.setIp(ip);
            sl.setCostMs(costMs);
            sl.setStatus(status);
            sl.setCreatedAt(LocalDateTime.now());
            sysLogService.recordLog(sl);
        } catch (Exception e) {
            // 日志写入失败绝不能影响主流程
            log.warn("[ApiCallLog] 日志写入失败: {}", e.getMessage());
        }
    }

    /** 获取真实客户端 IP（兼容代理转发） */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能包含多个 IP，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}