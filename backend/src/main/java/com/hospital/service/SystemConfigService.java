package com.hospital.service;

import java.util.Map;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {

    /**
     * 根据配置类型获取配置
     */
    Map<String, Object> getConfigByType(String configType);

    /**
     * 保存配置
     */
    void saveConfig(String configType, Map<String, Object> configData);

    /**
     * 获取所有配置
     */
    Map<String, Map<String, Object>> getAllConfigs();

    /**
     * 根据配置键获取配置值
     */
    String getConfigValue(String configKey);
}
