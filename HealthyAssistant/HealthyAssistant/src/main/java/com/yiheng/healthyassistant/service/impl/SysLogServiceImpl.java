package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.entity.SysLog;
import com.yiheng.healthyassistant.mapper.SysLogMapper;
import com.yiheng.healthyassistant.service.ISysLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统日志服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements ISysLogService {

    /**
     * 记录操作日志
     * 写入失败不影响主流程，仅打印警告
     */
    @Override
    public void recordLog(SysLog sysLog) {
        try {
            if (sysLog.getCreatedAt() == null) {
                sysLog.setCreatedAt(LocalDateTime.now());
            }
            this.save(sysLog);
        } catch (Exception e) {
            log.warn("[SysLog] 日志写入失败，已忽略: {}", e.getMessage());
        }
    }

    /**
     * 查询指定用户的操作历史（最近200条）
     */
    @Override
    public List<SysLog> getUserOperationHistory(Long userId) {
        return this.list(new LambdaQueryWrapper<SysLog>()
                .eq(SysLog::getUserId, userId)
                .orderByDesc(SysLog::getCreatedAt)
                .last("LIMIT 200"));
    }

    /**
     * 检测异常登录：近1小时同IP登录失败 ≥ 5 次则打印告警
     */
    @Override
    public void detectAnomalousLogin(Long userId, String loginIp) {
        if (loginIp == null || loginIp.isBlank()) return;
        LocalDateTime hourAgo = LocalDateTime.now().minusHours(1);
        long failCount = this.count(new LambdaQueryWrapper<SysLog>()
                .eq(SysLog::getLogType, "login_fail")
                .eq(SysLog::getIp, loginIp)
                .ge(SysLog::getCreatedAt, hourAgo));
        if (failCount >= 5) {
            log.warn("[Security] 异常登录告警！IP={} 近1小时失败 {} 次，userId={}",
                    loginIp, failCount, userId);
        }
    }

    /**
     * 统计系统性能指标（近24小时）
     */
    @Override
    public Map<String, Object> getSystemMetrics() {
        LocalDateTime dayAgo = LocalDateTime.now().minusDays(1);

        long apiCalls = this.count(new LambdaQueryWrapper<SysLog>()
                .eq(SysLog::getLogType, "api_call")
                .ge(SysLog::getCreatedAt, dayAgo));

        long totalOps = this.count(new LambdaQueryWrapper<SysLog>()
                .ge(SysLog::getCreatedAt, dayAgo));

        long failOps = this.count(new LambdaQueryWrapper<SysLog>()
                .eq(SysLog::getStatus, 0)
                .ge(SysLog::getCreatedAt, dayAgo));

        // 平均响应时间（仅有 cost_ms 字段的记录参与计算）
        List<SysLog> recentLogs = this.list(new LambdaQueryWrapper<SysLog>()
                .ge(SysLog::getCreatedAt, dayAgo)
                .isNotNull(SysLog::getCostMs));

        double avgCostMs = recentLogs.stream()
                .mapToInt(SysLog::getCostMs)
                .average()
                .orElse(0.0);

        // 日志类型分布
        List<SysLog> allToday = this.list(new LambdaQueryWrapper<SysLog>()
                .ge(SysLog::getCreatedAt, dayAgo)
                .select(SysLog::getLogType));
        Map<String, Long> typeDistribution = allToday.stream()
                .collect(Collectors.groupingBy(SysLog::getLogType, Collectors.counting()));

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("apiCallsLast24h",  apiCalls);
        metrics.put("totalOpsLast24h",  totalOps);
        metrics.put("failOpsLast24h",   failOps);
        metrics.put("failRate",         totalOps > 0
                ? String.format("%.1f%%", failOps * 100.0 / totalOps) : "0%");
        metrics.put("avgResponseMs",    String.format("%.0f", avgCostMs));
        metrics.put("typeDistribution", typeDistribution);
        return metrics;
    }
}