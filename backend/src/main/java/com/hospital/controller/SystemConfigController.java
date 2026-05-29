package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 根据配置类型获取配置
     */
    @GetMapping("/{configType}")
    public Result<Map<String, Object>> getConfigByType(@PathVariable String configType) {
        Map<String, Object> config = systemConfigService.getConfigByType(configType);
        return Result.success(config);
    }

    /**
     * 保存配置
     */
    @OperationLog("保存系统配置")
    @PutMapping("/{configType}")
    public Result<Void> saveConfig(@PathVariable String configType,
                                    @RequestBody Map<String, Object> configData) {
        systemConfigService.saveConfig(configType, configData);
        return Result.success("保存配置成功");
    }

    /**
     * 获取所有配置
     */
    @GetMapping("/all")
    public Result<Map<String, Map<String, Object>>> getAllConfigs() {
        Map<String, Map<String, Object>> configs = systemConfigService.getAllConfigs();
        return Result.success(configs);
    }
}
