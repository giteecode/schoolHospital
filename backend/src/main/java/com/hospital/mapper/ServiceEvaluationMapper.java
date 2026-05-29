package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.entity.ServiceEvaluation;
import com.hospital.vo.EvaluationDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 服务评价Mapper接口
 */
@Mapper
public interface ServiceEvaluationMapper extends BaseMapper<ServiceEvaluation> {

    /**
     * 分页查询评价详情（管理员端，含患者和医生信息）
     *
     * @param page 分页对象
     * @param doctorId 医生ID（可选）
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 评价详情列表
     */
    IPage<EvaluationDetailVO> selectEvaluationDetailPage(
            Page<?> page,
            @Param("doctorId") Long doctorId,
            @Param("patientId") Long patientId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /**
     * 查询医生的所有评价（用于计算满意度）
     *
     * @param doctorId 医生ID
     * @return 评价列表
     */
    List<ServiceEvaluation> selectByDoctorId(@Param("doctorId") Long doctorId);
}
