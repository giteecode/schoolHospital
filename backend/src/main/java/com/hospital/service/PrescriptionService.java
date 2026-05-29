package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.PrescriptionDTO;
import com.hospital.vo.MedicineVO;
import com.hospital.vo.PrescriptionVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 处方服务接口
 */
public interface PrescriptionService {

    /**
     * 创建处方
     */
    PrescriptionVO createPrescription(PrescriptionDTO dto);

    /**
     * 更新处方（仅未缴费状态可编辑）
     */
    PrescriptionVO updatePrescription(PrescriptionDTO dto);

    /**
     * 删除处方（仅未缴费状态可删除）
     */
    void deletePrescription(Long id);

    /**
     * 查询处方详情
     */
    PrescriptionVO getPrescriptionDetail(Long id);

    /**
     * 查询我的处方（医生）
     */
    Page<PrescriptionVO> getMyPrescriptions(Integer pageNum, Integer pageSize, String patientName, Integer prescriptionType, LocalDate startDate, LocalDate endDate);

    /**
     * 查询可用药品列表
     */
    List<MedicineVO> getAvailableMedicines(String keyword);

    /**
     * 医生查询处方列表
     */
    Page<PrescriptionVO> doctorListPrescriptions(Integer pageNum, Integer pageSize, String patientName, Integer prescriptionType, Integer status);

    /**
     * 管理员查询处方列表
     */
    Page<PrescriptionVO> adminListPrescriptions(Integer pageNum, Integer pageSize, Long departmentId, Long doctorId, String patientName, Integer prescriptionType, Integer status, LocalDate startDate, LocalDate endDate);

    /**
     * 查询患者的处方列表
     */
    List<PrescriptionVO> getPatientPrescriptions(Long patientId);

    /**
     * 查询病历的处方列表
     */
    List<PrescriptionVO> getMedicalRecordPrescriptions(Long medicalRecordId);

    /**
     * 获取处方统计数据
     */
    java.util.Map<String, Object> getPrescriptionStatistics();

    /**
     * 导出处方列表
     */
    void exportPrescriptions(javax.servlet.http.HttpServletResponse response, Long departmentId, Long doctorId, String patientName, Integer prescriptionType, Integer status, LocalDate startDate, LocalDate endDate);
}
