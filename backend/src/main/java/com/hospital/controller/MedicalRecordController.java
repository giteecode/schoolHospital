package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.MedicalRecordDTO;
import com.hospital.service.MedicalRecordService;
import com.hospital.vo.MedicalRecordVO;
import com.hospital.vo.MedicalRecordStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * 病历管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/medical-record")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    /**
     * 创建病历
     */
    @OperationLog("创建病历")
    @PostMapping("/create")
    public Result<MedicalRecordVO> createRecord(@Validated @RequestBody MedicalRecordDTO dto) {
        MedicalRecordVO vo = medicalRecordService.createRecord(dto);
        return Result.success("创建病历成功", vo);
    }

    /**
     * 更新病历
     */
    @OperationLog("更新病历")
    @PutMapping("/update")
    public Result<MedicalRecordVO> updateRecord(@Validated @RequestBody MedicalRecordDTO dto) {
        MedicalRecordVO vo = medicalRecordService.updateRecord(dto);
        return Result.success("更新病历成功", vo);
    }

    /**
     * 提交病历
     */
    @OperationLog("提交病历")
    @PostMapping("/submit/{id}")
    public Result<Void> submitRecord(@PathVariable Long id) {
        medicalRecordService.submitRecord(id);
        return Result.success("提交病历成功");
    }

    /**
     * 查询患者历史病历
     */
    @GetMapping("/patient-history/{patientId}")
    public Result<List<MedicalRecordVO>> getPatientHistory(@PathVariable Long patientId) {
        List<MedicalRecordVO> records = medicalRecordService.getPatientHistory(patientId);
        return Result.success(records);
    }

    /**
     * 查询我的病历（医生）
     */
    @GetMapping("/my-records")
    public Result<Page<MedicalRecordVO>> getMyRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<MedicalRecordVO> page = medicalRecordService.getMyRecords(pageNum, pageSize, patientName, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 查询病历详情
     */
    @GetMapping("/detail/{id}")
    public Result<MedicalRecordVO> getRecordDetail(@PathVariable Long id) {
        MedicalRecordVO vo = medicalRecordService.getRecordDetail(id);
        return Result.success(vo);
    }

    /**
     * 管理员查询病历列表
     */
    @GetMapping("/admin/list")
    public Result<Page<MedicalRecordVO>> adminListRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<MedicalRecordVO> page = medicalRecordService.adminListRecords(pageNum, pageSize, departmentId, doctorId, patientName, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 删除病历
     */
    @OperationLog("删除病历")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        medicalRecordService.deleteRecord(id);
        return Result.success("删除病历成功");
    }

    /**
     * 获取病历统计数据
     */
    @GetMapping("/statistics")
    public Result<MedicalRecordStatisticsVO> getStatistics() {
        MedicalRecordStatisticsVO statistics = medicalRecordService.getStatistics();
        return Result.success(statistics);
    }

    /**
     * 导出病历列表
     */
    @GetMapping("/export")
    public void exportRecords(
            HttpServletResponse response,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        medicalRecordService.exportRecords(response, departmentId, doctorId, patientName, startDate, endDate);
    }
}
