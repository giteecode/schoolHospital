package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.PrescriptionDTO;
import com.hospital.service.PrescriptionService;
import com.hospital.vo.MedicineVO;
import com.hospital.vo.PrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * 处方管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/prescription")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    /**
     * 创建处方
     */
    @OperationLog("创建处方")
    @PostMapping("/create")
    public Result<PrescriptionVO> createPrescription(@Validated @RequestBody PrescriptionDTO dto) {
        PrescriptionVO vo = prescriptionService.createPrescription(dto);
        return Result.success("创建处方成功", vo);
    }

    /**
     * 更新处方
     */
    @OperationLog("更新处方")
    @PutMapping("/update")
    public Result<PrescriptionVO> updatePrescription(@Validated @RequestBody PrescriptionDTO dto) {
        PrescriptionVO vo = prescriptionService.updatePrescription(dto);
        return Result.success("更新处方成功", vo);
    }

    /**
     * 删除处方
     */
    @OperationLog("删除处方")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePrescription(@PathVariable Long id) {
        prescriptionService.deletePrescription(id);
        return Result.success("删除处方成功");
    }

    /**
     * 查询处方详情
     */
    @GetMapping("/detail/{id}")
    public Result<PrescriptionVO> getPrescriptionDetail(@PathVariable Long id) {
        PrescriptionVO vo = prescriptionService.getPrescriptionDetail(id);
        return Result.success(vo);
    }

    /**
     * 查询我的处方（医生）
     */
    @GetMapping("/my-prescriptions")
    public Result<Page<PrescriptionVO>> getMyPrescriptions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) Integer prescriptionType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<PrescriptionVO> page = prescriptionService.getMyPrescriptions(pageNum, pageSize, patientName, prescriptionType, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 查询可用药品列表
     */
    @GetMapping("/available-medicines")
    public Result<List<MedicineVO>> getAvailableMedicines(@RequestParam(required = false) String keyword) {
        List<MedicineVO> medicines = prescriptionService.getAvailableMedicines(keyword);
        return Result.success(medicines);
    }

    /**
     * 医生查询处方列表
     */
    @GetMapping("/doctor/list")
    public Result<Page<PrescriptionVO>> doctorListPrescriptions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) Integer prescriptionType,
            @RequestParam(required = false) Integer status) {
        Page<PrescriptionVO> page = prescriptionService.doctorListPrescriptions(pageNum, pageSize, patientName, prescriptionType, status);
        return Result.success(page);
    }

    /**
     * 管理员查询处方列表
     */
    @GetMapping("/admin/list")
    public Result<Page<PrescriptionVO>> adminListPrescriptions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) Integer prescriptionType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<PrescriptionVO> page = prescriptionService.adminListPrescriptions(pageNum, pageSize, departmentId, doctorId, patientName, prescriptionType, status, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 查询患者的处方列表
     */
    @GetMapping("/patient/{patientId}")
    public Result<List<PrescriptionVO>> getPatientPrescriptions(@PathVariable Long patientId) {
        List<PrescriptionVO> prescriptions = prescriptionService.getPatientPrescriptions(patientId);
        return Result.success(prescriptions);
    }

    /**
     * 查询病历的处方列表
     */
    @GetMapping("/medical-record/{medicalRecordId}")
    public Result<List<PrescriptionVO>> getMedicalRecordPrescriptions(@PathVariable Long medicalRecordId) {
        List<PrescriptionVO> prescriptions = prescriptionService.getMedicalRecordPrescriptions(medicalRecordId);
        return Result.success(prescriptions);
    }

    /**
     * 获取处方统计数据
     */
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> getPrescriptionStatistics() {
        java.util.Map<String, Object> statistics = prescriptionService.getPrescriptionStatistics();
        return Result.success(statistics);
    }

    /**
     * 导出处方列表
     */
    @GetMapping("/export")
    public void exportPrescriptions(
            HttpServletResponse response,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) Integer prescriptionType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        prescriptionService.exportPrescriptions(response, departmentId, doctorId, patientName, prescriptionType, status, startDate, endDate);
    }
}
