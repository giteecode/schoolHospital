package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.DischargeDTO;
import com.hospital.dto.IsolationRecordDTO;
import com.hospital.service.IsolationRecordService;
import com.hospital.vo.IsolationRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 住院记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/isolation-records")
public class IsolationRecordController {

    @Autowired
    private IsolationRecordService isolationRecordService;

    /**
     * 创建住院记录（医生端和管理端都可访问）
     */
    @OperationLog("创建住院记录")
    @PostMapping
    public Result<Void> createRecord(@Validated @RequestBody IsolationRecordDTO dto) {
        isolationRecordService.createRecord(dto);
        return Result.success("创建记录成功");
    }

    /**
     * 更新记录（医生端和管理端都可访问）
     */
    @OperationLog("更新住院记录")
    @PutMapping("/{id}")
    public Result<Void> updateRecord(@PathVariable Long id, @Validated @RequestBody IsolationRecordDTO dto) {
        isolationRecordService.updateRecord(id, dto);
        return Result.success("更新记录成功");
    }

    /**
     * 删除记录（医生端和管理端都可访问）
     */
    @OperationLog("删除住院记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        isolationRecordService.deleteRecord(id);
        return Result.success("删除记录成功");
    }

    /**
     * 根据ID查询记录
     */
    @GetMapping("/{id}")
    public Result<IsolationRecordVO> getRecordById(@PathVariable Long id) {
        IsolationRecordVO vo = isolationRecordService.getRecordById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询记录列表（医生端和管理端都可访问）
     */
    @GetMapping("/page")
    public Result<Page<IsolationRecordVO>> getRecordPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long wardId,
            @RequestParam(required = false) Long patientId) {
        Page<IsolationRecordVO> page = isolationRecordService.getRecordPage(pageNum, pageSize, keyword, status, wardId, patientId);
        return Result.success(page);
    }

    /**
     * 办理入住
     */
    @OperationLog("办理住院入住")
    @PutMapping("/{id}/admit")
    public Result<Void> admitPatient(@PathVariable Long id) {
        isolationRecordService.admitPatient(id);
        return Result.success("办理入住成功");
    }

    /**
     * 办理出院（医生端和管理端都可访问）
     */
    @OperationLog("办理住院出院")
    @PutMapping("/{id}/discharge")
    public Result<Void> dischargePatient(@PathVariable Long id, @Validated @RequestBody DischargeDTO dto) {
        isolationRecordService.dischargePatient(id, dto);
        return Result.success("办理出院成功");
    }

    /**
     * 获取患者住院历史
     */
    @GetMapping("/patient/{patientId}")
    public Result<List<IsolationRecordVO>> getPatientRecords(@PathVariable Long patientId) {
        List<IsolationRecordVO> list = isolationRecordService.getPatientRecords(patientId);
        return Result.success(list);
    }

    /**
     * 获取患者列表（用于下拉选择）
     */
    @GetMapping("/patients")
    public Result<List<com.hospital.vo.UserVO>> getPatientList() {
        List<com.hospital.vo.UserVO> patients = isolationRecordService.getPatientList();
        return Result.success(patients);
    }

    /**
     * 获取医生列表（用于下拉选择）
     */
    @GetMapping("/doctors")
    public Result<List<com.hospital.vo.DoctorInfoVO>> getDoctorList() {
        List<com.hospital.vo.DoctorInfoVO> doctors = isolationRecordService.getDoctorList();
        return Result.success(doctors);
    }
}
