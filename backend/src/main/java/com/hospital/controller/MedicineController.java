package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.MedicineDTO;
import com.hospital.service.MedicineService;
import com.hospital.vo.MedicineVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 药品信息管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    /**
     * 创建药品
     */
    @OperationLog("创建药品")
    @PostMapping
    @RequirePermission("pharmacy:medicine:create")
    public Result<Void> createMedicine(@Validated @RequestBody MedicineDTO medicineDTO) {
        medicineService.createMedicine(medicineDTO);
        return Result.success("创建药品成功");
    }

    /**
     * 更新药品
     */
    @OperationLog("更新药品")
    @PutMapping("/{id}")
    @RequirePermission("pharmacy:medicine:update")
    public Result<Void> updateMedicine(@PathVariable Long id,
                                       @Validated @RequestBody MedicineDTO medicineDTO) {
        medicineService.updateMedicine(id, medicineDTO);
        return Result.success("更新药品成功");
    }

    /**
     * 删除药品
     */
    @OperationLog("删除药品")
    @DeleteMapping("/{id}")
    @RequirePermission("pharmacy:medicine:delete")
    public Result<Void> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return Result.success("删除药品成功");
    }

    /**
     * 根据ID查询药品
     */
    @GetMapping("/{id}")
    @RequirePermission("pharmacy:medicine:view")
    public Result<MedicineVO> getMedicineById(@PathVariable Long id) {
        MedicineVO medicineVO = medicineService.getMedicineById(id);
        return Result.success(medicineVO);
    }

    /**
     * 分页查询药品列表
     */
    @GetMapping("/page")
    @RequirePermission("pharmacy:medicine:view")
    public Result<Page<MedicineVO>> getMedicinePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer medicineType) {
        Page<MedicineVO> page = medicineService.getMedicinePage(pageNum, pageSize, keyword, medicineType);
        return Result.success(page);
    }

    /**
     * 查询所有启用的药品
     */
    @GetMapping("/active")
    public Result<List<MedicineVO>> getAllActiveMedicines() {
        List<MedicineVO> medicines = medicineService.getAllActiveMedicines();
        return Result.success(medicines);
    }
}
