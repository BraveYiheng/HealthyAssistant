package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.entity.SysLog;

/**
 * 系统日志服务接口
 * 对应模块：【数据监控】
 *
 * @author 梁毅恒
 */
public interface ISysLogService extends IService<SysLog> {

    /**
     * 记录操作日志
     */
    void recordLog(SysLog sysLog);

    /**
     * 获取用户操作历史
     */
    java.util.List<SysLog> getUserOperationHistory(Long userId);

    /**
     * 检测异常登录
     */
    void detectAnomalousLogin(Long userId, String loginIp);

    /**
     * 统计系统性能指标
     */
    java.util.Map<String, Object> getSystemMetrics();
}

