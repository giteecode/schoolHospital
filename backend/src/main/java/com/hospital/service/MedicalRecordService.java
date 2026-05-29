package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.MedicalRecordDTO;
import com.hospital.vo.MedicalRecordVO;
import com.hospital.vo.MedicalRecordStatisticsVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 病历服务接口
 */
public interface MedicalRecordService {

    /**
     * 创建病历
     */
    MedicalRecordVO createRecord(MedicalRecordDTO dto);

    /**
     * 更新病历（仅草稿状态可编辑）
     */
    MedicalRecordVO updateRecord(MedicalRecordDTO dto);

    /**
     * 提交病历（草稿变为已提交）
     */
    void submitRecord(Long id);

    /**
     * 查询患者历史病历
     */
    List<MedicalRecordVO> getPatientHistory(Long patientId);

    /**
     * 查询我的病历（医生）
     */
    Page<MedicalRecordVO> getMyRecords(Integer pageNum, Integer pageSize, String patientName, LocalDate startDate, LocalDate endDate);

    /**
     * 查询病历详情
     */
    MedicalRecordVO getRecordDetail(Long id);

    /**
     * 管理员查询病历列表
     */
    Page<MedicalRecordVO> adminListRecords(Integer pageNum, Integer pageSize, Long departmentId, Long doctorId, String patientName, LocalDate startDate, LocalDate endDate);

    /**
     * 删除病历（软删除）
     */
    void deleteRecord(Long id);

    /**
     * 获取病历统计数据
     */
    MedicalRecordStatisticsVO getStatistics();

    /**
     * 导出病历列表
     */
    void exportRecords(javax.servlet.http.HttpServletResponse response, Long departmentId, Long doctorId, String patientName, LocalDate startDate, LocalDate endDate);
}
