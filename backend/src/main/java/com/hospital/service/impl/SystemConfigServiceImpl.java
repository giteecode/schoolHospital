package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.entity.SysConfig;
import com.hospital.exception.BusinessException;
import com.hospital.mapper.SystemConfigMapper;
import com.hospital.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务实现类
 */
@Slf4j
@Service
public class SystemConfigServiceImpl implements SystemConfigService {

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, Object> getConfigByType(String configType) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigType, configType);
        List<SysConfig> configs = systemConfigMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        for (SysConfig config : configs) {
            // 移除配置类型前缀，只保留键名
            String key = config.getConfigKey().replace(configType + ".", "");
            result.put(key, parseConfigValue(config.getConfigValue()));
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfig(String configType, Map<String, Object> configData) {
        for (Map.Entry<String, Object> entry : configData.entrySet()) {
            String configKey = configType + "." + entry.getKey();
            String configValue = convertToString(entry.getValue());

            // 查询是否已存在
            LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysConfig::getConfigKey, configKey);
            SysConfig existingConfig = systemConfigMapper.selectOne(wrapper);

            if (existingConfig != null) {
                // 更新
                existingConfig.setConfigValue(configValue);
                systemConfigMapper.updateById(existingConfig);
            } else {
                // 新增
                SysConfig newConfig = new SysConfig();
                newConfig.setConfigKey(configKey);
                newConfig.setConfigValue(configValue);
                newConfig.setConfigType(configType);
                systemConfigMapper.insert(newConfig);
            }
        }

        log.info("保存系统配置成功: configType={}", configType);
    }

    @Override
    public Map<String, Map<String, Object>> getAllConfigs() {
        List<SysConfig> allConfigs = systemConfigMapper.selectList(null);

        Map<String, Map<String, Object>> result = new HashMap<>();
        for (SysConfig config : allConfigs) {
            String configType = config.getConfigType();
            if (!result.containsKey(configType)) {
                result.put(configType, new HashMap<>());
            }

            String key = config.getConfigKey().replace(configType + ".", "");
            result.get(configType).put(key, parseConfigValue(config.getConfigValue()));
        }

        return result;
    }

    @Override
    public String getConfigValue(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = systemConfigMapper.selectOne(wrapper);

        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 解析配置值（支持布尔值和数字）
     */
    private Object parseConfigValue(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        // 尝试解析为布尔值
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }

        // 尝试解析为数字
        try {
            if (value.contains(".")) {
                return Double.parseDouble(value);
            } else {
                return Integer.parseInt(value);
            }
        } catch (NumberFormatException e) {
            // 不是数字，返回原字符串
            return value;
        }
    }

    /**
     * 将对象转换为字符串
     */
    private String convertToString(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString();
    }
}
