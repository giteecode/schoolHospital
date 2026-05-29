package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.DoctorInfoDTO;
import com.hospital.service.DoctorInfoService;
import com.hospital.vo.DoctorInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生信息管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/doctor")
public class DoctorInfoController {

    @Autowired
    private DoctorInfoService doctorInfoService;

    /**
     * 创建医生信息
     */
    @OperationLog("创建医生信息")
    @PostMapping
    public Result<Void> createDoctorInfo(@Validated @RequestBody DoctorInfoDTO doctorInfoDTO) {
        doctorInfoService.createDoctorInfo(doctorInfoDTO);
        return Result.success("创建医生信息成功");
    }

    /**
     * 更新医生信息
     */
    @OperationLog("更新医生信息")
    @PutMapping("/{id}")
    public Result<Void> updateDoctorInfo(@PathVariable Long id,
                                         @Validated @RequestBody DoctorInfoDTO doctorInfoDTO) {
        doctorInfoService.updateDoctorInfo(id, doctorInfoDTO);
        return Result.success("更新医生信息成功");
    }

    /**
     * 删除医生信息
     */
    @OperationLog("删除医生信息")
    @DeleteMapping("/{id}")
    public Result<Void> deleteDoctorInfo(@PathVariable Long id) {
        doctorInfoService.deleteDoctorInfo(id);
        return Result.success("删除医生信息成功");
    }

    /**
     * 根据ID查询医生信息
     */
    @GetMapping("/{id}")
    public Result<DoctorInfoVO> getDoctorInfoById(@PathVariable Long id) {
        DoctorInfoVO doctorInfoVO = doctorInfoService.getDoctorInfoById(id);
        return Result.success(doctorInfoVO);
    }

    /**
     * 分页查询医生信息列表
     */
    @GetMapping("/page")
    public Result<Page<DoctorInfoVO>> getDoctorInfoPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword) {
        Page<DoctorInfoVO> page = doctorInfoService.getDoctorInfoPage(pageNum, pageSize, departmentId, keyword);
        return Result.success(page);
    }

    /**
     * 根据科室ID查询医生列表
     */
    @GetMapping("/department/{departmentId}")
    public Result<List<DoctorInfoVO>> getDoctorsByDepartmentId(@PathVariable Long departmentId) {
        List<DoctorInfoVO> doctors = doctorInfoService.getDoctorsByDepartmentId(departmentId);
        return Result.success(doctors);
    }

    /**
     * 根据用户ID查询医生信息
     */
    @GetMapping("/user/{userId}")
    public Result<DoctorInfoVO> getDoctorInfoByUserId(@PathVariable Long userId) {
        DoctorInfoVO doctorInfoVO = doctorInfoService.getDoctorInfoByUserId(userId);
        return Result.success(doctorInfoVO);
    }
}
