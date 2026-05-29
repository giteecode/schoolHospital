package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.DepartmentDTO;
import com.hospital.service.DepartmentService;
import com.hospital.vo.DepartmentStatisticsVO;
import com.hospital.vo.DepartmentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 科室管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * 创建科室
     */
    @OperationLog("创建科室")
    @PostMapping
    public Result<Void> createDepartment(@Validated @RequestBody DepartmentDTO departmentDTO) {
        departmentService.createDepartment(departmentDTO);
        return Result.success("创建科室成功");
    }

    /**
     * 更新科室
     */
    @OperationLog("更新科室")
    @PutMapping("/{id}")
    public Result<Void> updateDepartment(@PathVariable Long id,
                                         @Validated @RequestBody DepartmentDTO departmentDTO) {
        departmentService.updateDepartment(id, departmentDTO);
        return Result.success("更新科室成功");
    }

    /**
     * 删除科室
     */
    @OperationLog("删除科室")
    @DeleteMapping("/{id}")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return Result.success("删除科室成功");
    }

    /**
     * 根据ID查询科室
     */
    @GetMapping("/{id}")
    public Result<DepartmentVO> getDepartmentById(@PathVariable Long id) {
        DepartmentVO departmentVO = departmentService.getDepartmentById(id);
        return Result.success(departmentVO);
    }

    /**
     * 分页查询科室列表
     */
    @GetMapping("/page")
    public Result<Page<DepartmentVO>> getDepartmentPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<DepartmentVO> page = departmentService.getDepartmentPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    /**
     * 查询所有正常状态的科室
     */
    @GetMapping("/active")
    public Result<List<DepartmentVO>> getAllActiveDepartments() {
        List<DepartmentVO> departments = departmentService.getAllActiveDepartments();
        return Result.success(departments);
    }

    /**
     * 获取科室统计信息（包含医生数量）
     */
    @GetMapping("/statistics")
    public Result<List<DepartmentStatisticsVO>> getDepartmentStatistics() {
        List<DepartmentStatisticsVO> statistics = departmentService.getDepartmentStatistics();
        return Result.success(statistics);
    }
}
