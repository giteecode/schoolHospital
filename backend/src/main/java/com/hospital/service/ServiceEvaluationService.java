package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.EvaluationSubmitDTO;
import com.hospital.vo.DoctorSatisfactionVO;
import com.hospital.vo.EvaluationDetailVO;
import com.hospital.vo.EvaluationVO;

/**
 * 服务评价Service接口
 */
public interface ServiceEvaluationService {

    /**
     * 提交评价
     *
     * @param dto 评价提交DTO
     */
    void submitEvaluation(EvaluationSubmitDTO dto);

    /**
     * 查看我的评价
     *
     * @param appointmentId 预约ID
     * @return 评价详情
     */
    EvaluationVO getMyEvaluation(Long appointmentId);

    /**
     * 检查预约是否已评价
     *
     * @param appointmentId 预约ID
     * @return true-已评价，false-未评价
     */
    Boolean checkEvaluated(Long appointmentId);

    /**
     * 批量检查预约是否已评价
     *
     * @param appointmentIds 预约ID列表
     * @return Map<预约ID, 是否已评价>
     */
    java.util.Map<Long, Boolean> batchCheckEvaluated(java.util.List<Long> appointmentIds);

    /**
     * 获取医生评分
     *
     * @param doctorId 医生ID
     * @return 医生评分
     */
    DoctorSatisfactionVO getDoctorSatisfaction(Long doctorId);

    /**
     * 分页查询所有评价（管理员）
     *
     * @param current 当前页
     * @param size 每页大小
     * @param doctorId 医生ID（可选）
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 评价详情分页
     */
    IPage<EvaluationDetailVO> listEvaluations(Integer current, Integer size,
                                               Long doctorId, Long patientId,
                                               String startDate, String endDate);

    /**
     * 删除评价（管理员）
     *
     * @param id 评价ID
     */
    void deleteEvaluation(Long id);
}
