package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.ExaminationRequestDTO;
import com.hospital.vo.ExaminationRequestVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 检查服务接口
 */
public interface ExaminationRequestService {

    /**
     * 创建检查
     */
    ExaminationRequestVO createExamination(ExaminationRequestDTO dto);

    /**
     * 批量创建检查
     */
    List<ExaminationRequestVO> batchCreateExaminations(List<ExaminationRequestDTO> dtoList);

    /**
     * 查询病历的检查列表
     */
    List<ExaminationRequestVO> getExaminationsByMedicalRecord(Long medicalRecordId);

    /**
     * 查询患者的检查列表
     */
    List<ExaminationRequestVO> getExaminationsByPatient(Long patientId);

    /**
     * 查询检查详情
     */
    ExaminationRequestVO getExaminationDetail(Long id);

    /**
     * 删除检查
     */
    void deleteExamination(Long id);

    /**
     * 管理员分页查询检查列表
     */
    Page<ExaminationRequestVO> adminPageExaminations(Integer pageNum, Integer pageSize, String patientName, String doctorName, Integer examType, Integer status, LocalDate startDate, LocalDate endDate);

    /**
     * 更新检查结果
     */
    void updateExaminationResult(Long id, String examResult);
}
