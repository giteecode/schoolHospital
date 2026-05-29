package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.InventoryChangeDTO;
import com.hospital.dto.InventoryConfigDTO;
import com.hospital.service.MedicineInventoryService;
import com.hospital.vo.InventoryAlertVO;
import com.hospital.vo.InventoryLogVO;
import com.hospital.vo.MedicineInventoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 药品库存管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/inventory")
public class MedicineInventoryController {

    @Autowired
    private MedicineInventoryService medicineInventoryService;

    /**
     * 分页查询库存列表
     */
    @GetMapping("/page")
    @RequirePermission("pharmacy:inventory:view")
    public Result<Page<MedicineInventoryVO>> getInventoryPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean alertOnly) {
        Page<MedicineInventoryVO> page = medicineInventoryService.getInventoryPage(pageNum, pageSize, keyword, alertOnly);
        return Result.success(page);
    }

    /**
     * 根据药品ID查询库存
     */
    @GetMapping("/medicine/{medicineId}")
    @RequirePermission("pharmacy:inventory:view")
    public Result<MedicineInventoryVO> getInventoryByMedicineId(@PathVariable Long medicineId) {
        MedicineInventoryVO inventory = medicineInventoryService.getInventoryByMedicineId(medicineId);
        return Result.success(inventory);
    }

    /**
     * 更新库存（入库/出库/调整）
     */
    @OperationLog("更新药品库存")
    @PostMapping("/change")
    @RequirePermission(value = {"pharmacy:inventory:in", "pharmacy:inventory:out", "pharmacy:inventory:adjust"}, logical = RequirePermission.Logical.OR)
    public Result<Void> updateInventory(@Validated @RequestBody InventoryChangeDTO dto) {
        medicineInventoryService.updateInventory(dto);
        return Result.success("库存更新成功");
    }

    /**
     * 更新库存配置（最小库存、仓库位置）
     */
    @OperationLog("更新库存配置")
    @PostMapping("/config")
    //@RequirePermission("pharmacy:inventory:config")
    public Result<Void> updateInventoryConfig(@Validated @RequestBody InventoryConfigDTO dto) {
        medicineInventoryService.updateInventoryConfig(dto);
        return Result.success("库存配置更新成功");
    }

    /**
     * 查询库存变动日志
     */
    @GetMapping("/logs/{medicineId}")
    @RequirePermission("pharmacy:inventory:view")
    public Result<Page<InventoryLogVO>> getInventoryLogs(
            @PathVariable Long medicineId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<InventoryLogVO> page = medicineInventoryService.getInventoryLogs(medicineId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取库存预警列表
     */
    @GetMapping("/alerts")
    @RequirePermission("pharmacy:alert:view")
    public Result<List<InventoryAlertVO>> getInventoryAlerts() {
        List<InventoryAlertVO> alerts = medicineInventoryService.getInventoryAlerts();
        return Result.success(alerts);
    }

    /**
     * 获取预警数量
     */
    @GetMapping("/alert-count")
    public Result<Long> getAlertCount() {
        Long count = medicineInventoryService.getAlertCount();
        return Result.success(count);
    }
}
