package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.entity.SysConfig;
import com.yiheng.healthyassistant.mapper.SysConfigMapper;
import com.yiheng.healthyassistant.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 系统配置服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements ISysConfigService {

    /**
     * 按 config_key 获取配置值，不存在则返回 null
     */
    @Override
    public String getConfigValue(String configKey) {
        SysConfig config = this.getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey));
        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 更新指定配置项的值
     * 若配置项不存在则打印警告，不抛异常（避免中断主流程）
     */
    @Override
    public void updateConfig(String configKey, String configValue) {
        SysConfig config = this.getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey));
        if (config == null) {
            log.warn("[SysConfig] 配置项不存在，跳过更新: {}", configKey);
            return;
        }
        config.setConfigValue(configValue);
        config.setUpdatedAt(LocalDateTime.now());
        this.updateById(config);
        log.info("[SysConfig] 配置已更新: {} = {}", configKey, configValue);
    }

    /**
     * 更新 AI Prompt 模板（key = ai_prompt_assess，管理员调优入口）
     */
    @Override
    public void updateAiPromptTemplate(String promptTemplate) {
        updateConfig("ai_prompt_assess", promptTemplate);
    }

    /**
     * 获取预设习惯最大数量（key = habit_preset_max）
     */
    @Override
    public String getPresetHabitsJson() {
        return getConfigValue("habit_preset_max");
    }
}