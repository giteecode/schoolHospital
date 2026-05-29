package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.ExaminationRequestDTO;
import com.hospital.service.ExaminationRequestService;
import com.hospital.vo.ExaminationRequestVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 检查控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/examinations")
public class ExaminationRequestController {

    @Autowired
    private ExaminationRequestService examinationRequestService;

    /**
     * 创建检查
     */
    @OperationLog("创建检查")
    @PostMapping
    public Result<ExaminationRequestVO> createExamination(@Validated @RequestBody ExaminationRequestDTO dto) {
        log.info("创建检查: {}", dto);
        ExaminationRequestVO vo = examinationRequestService.createExamination(dto);
        return Result.success(vo);
    }

    /**
     * 批量创建检查
     */
    @OperationLog("批量创建检查")
    @PostMapping("/batch")
    public Result<List<ExaminationRequestVO>> batchCreateExaminations(@Validated @RequestBody List<ExaminationRequestDTO> dtoList) {
        log.info("批量创建检查，数量: {}", dtoList.size());
        List<ExaminationRequestVO> voList = examinationRequestService.batchCreateExaminations(dtoList);
        return Result.success(voList);
    }

    /**
     * 查询病历的检查列表
     */
    @GetMapping("/medical-record/{medicalRecordId}")
    public Result<List<ExaminationRequestVO>> getExaminationsByMedicalRecord(@PathVariable Long medicalRecordId) {
        log.info("查询病历的检查列表，病历ID: {}", medicalRecordId);
        List<ExaminationRequestVO> list = examinationRequestService.getExaminationsByMedicalRecord(medicalRecordId);
        return Result.success(list);
    }

    /**
     * 查询患者的检查列表
     */
    @GetMapping("/patient/{patientId}")
    public Result<List<ExaminationRequestVO>> getExaminationsByPatient(@PathVariable Long patientId) {
        log.info("查询患者的检查列表，患者ID: {}", patientId);
        List<ExaminationRequestVO> list = examinationRequestService.getExaminationsByPatient(patientId);
        return Result.success(list);
    }

    /**
     * 查询检查详情
     */
    @GetMapping("/{id}")
    public Result<ExaminationRequestVO> getExaminationDetail(@PathVariable Long id) {
        log.info("查询检查详情，ID: {}", id);
        ExaminationRequestVO vo = examinationRequestService.getExaminationDetail(id);
        return Result.success(vo);
    }

    /**
     * 删除检查
     */
    @OperationLog("删除检查")
    @DeleteMapping("/{id}")
    public Result<Void> deleteExamination(@PathVariable Long id) {
        log.info("删除检查，ID: {}", id);
        examinationRequestService.deleteExamination(id);
        return Result.success();
    }

    /**
     * 管理员分页查询检查列表
     */
    @GetMapping("/admin/page")
    public Result<Page<ExaminationRequestVO>> adminPageExaminations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) String doctorName,
            @RequestParam(required = false) Integer examType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("管理员分页查询检查列表");
        Page<ExaminationRequestVO> page = examinationRequestService.adminPageExaminations(
                pageNum, pageSize, patientName, doctorName, examType, status, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 更新检查结果
     */
    @OperationLog("更新检查结果")
    @PutMapping("/{id}/result")
    public Result<Void> updateExaminationResult(
            @PathVariable Long id,
            @RequestParam String examResult) {
        log.info("更新检查结果，ID: {}, 结果: {}", id, examResult);
        examinationRequestService.updateExaminationResult(id, examResult);
        return Result.success();
    }
}
