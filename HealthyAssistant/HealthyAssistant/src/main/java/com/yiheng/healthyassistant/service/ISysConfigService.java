package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.entity.SysConfig;

/**
 * 系统配置服务接口
 * 对应模块：【系统配置】
 *
 * @author 梁毅恒
 */
public interface ISysConfigService extends IService<SysConfig> {

    /**
     * 获取配置值
     */
    String getConfigValue(String configKey);

    /**
     * 更新配置
     */
    void updateConfig(String configKey, String configValue);

    /**
     * 更新 AI Prompt 模板
     */
    void updateAiPromptTemplate(String promptTemplate);

    /**
     * 获取预设习惯库
     */
    String getPresetHabitsJson();
}

