package com.hospital.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.EvaluationSubmitDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.DoctorInfo;
import com.hospital.entity.ServiceEvaluation;
import com.hospital.entity.SysUser;
import com.hospital.exception.BusinessException;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.mapper.DoctorInfoMapper;
import com.hospital.mapper.ServiceEvaluationMapper;
import com.hospital.mapper.UserMapper;
import com.hospital.service.ServiceEvaluationService;
import com.hospital.utils.UserContext;
import com.hospital.vo.DoctorSatisfactionVO;
import com.hospital.vo.EvaluationDetailVO;
import com.hospital.vo.EvaluationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 服务评价Service实现类
 */
@Slf4j
@Service
public class ServiceEvaluationServiceImpl implements ServiceEvaluationService {

    @Autowired
    private ServiceEvaluationMapper evaluationMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DoctorInfoMapper doctorInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitEvaluation(EvaluationSubmitDTO dto) {
        Long currentUserId = UserContext.getUserId();

        // 1. 验证预约是否存在
        Appointment appointment = appointmentMapper.selectById(dto.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证预约状态是否为"已就诊"
        if (appointment.getStatus() != 2) {
            throw new BusinessException("只能对已就诊的预约进行评价");
        }

        // 3. 验证预约是否属于当前患者
        if (!appointment.getPatientId().equals(currentUserId)) {
            throw new BusinessException("只能评价自己的预约");
        }

        // 4. 检查是否已经评价过
        LambdaQueryWrapper<ServiceEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceEvaluation::getAppointmentId, dto.getAppointmentId())
               .eq(ServiceEvaluation::getDeleted, 0);
        Long count = evaluationMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("该预约已经评价过了");
        }

        // 5. 保存评价数据
        ServiceEvaluation evaluation = new ServiceEvaluation();
        evaluation.setAppointmentId(dto.getAppointmentId());
        evaluation.setPatientId(appointment.getPatientId());
        evaluation.setDoctorId(appointment.getDoctorId());
        evaluation.setServiceScore(dto.getServiceScore());
        evaluation.setEnvironmentScore(dto.getEnvironmentScore());
        evaluation.setAttitudeScore(dto.getAttitudeScore());
        evaluation.setContent(dto.getContent());

        evaluationMapper.insert(evaluation);
        log.info("患者 {} 提交了预约 {} 的评价", currentUserId, dto.getAppointmentId());
    }

    @Override
    public EvaluationVO getMyEvaluation(Long appointmentId) {
        Long currentUserId = UserContext.getUserId();

        // 验证预约是否属于当前患者
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!appointment.getPatientId().equals(currentUserId)) {
            throw new BusinessException("只能查看自己的评价");
        }

        // 查询评价
        LambdaQueryWrapper<ServiceEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceEvaluation::getAppointmentId, appointmentId)
               .eq(ServiceEvaluation::getDeleted, 0);
        ServiceEvaluation evaluation = evaluationMapper.selectOne(wrapper);

        if (evaluation == null) {
            return null;
        }

        EvaluationVO vo = new EvaluationVO();
        BeanUtil.copyProperties(evaluation, vo);
        return vo;
    }

    @Override
    public Boolean checkEvaluated(Long appointmentId) {
        LambdaQueryWrapper<ServiceEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceEvaluation::getAppointmentId, appointmentId)
               .eq(ServiceEvaluation::getDeleted, 0);
        Long count = evaluationMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public java.util.Map<Long, Boolean> batchCheckEvaluated(java.util.List<Long> appointmentIds) {
        java.util.Map<Long, Boolean> result = new java.util.HashMap<>();

        if (appointmentIds == null || appointmentIds.isEmpty()) {
            return result;
        }

        // 批量查询所有预约的评价状态
        LambdaQueryWrapper<ServiceEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ServiceEvaluation::getAppointmentId, appointmentIds)
               .eq(ServiceEvaluation::getDeleted, 0)
               .select(ServiceEvaluation::getAppointmentId);

        List<ServiceEvaluation> evaluations = evaluationMapper.selectList(wrapper);

        // 将已评价的预约ID放入Set中
        java.util.Set<Long> evaluatedIds = evaluations.stream()
                .map(ServiceEvaluation::getAppointmentId)
                .collect(java.util.stream.Collectors.toSet());

        // 构建返回结果
        for (Long appointmentId : appointmentIds) {
            result.put(appointmentId, evaluatedIds.contains(appointmentId));
        }

        return result;
    }

    @Override
    public DoctorSatisfactionVO getDoctorSatisfaction(Long doctorId) {
        // 如果传入的是 userId，需要先查询对应的 doctorId
        // 先尝试通过 userId 查询 DoctorInfo
        LambdaQueryWrapper<DoctorInfo> doctorWrapper = new LambdaQueryWrapper<>();
        doctorWrapper.eq(DoctorInfo::getUserId, doctorId);
        DoctorInfo doctorInfo = doctorInfoMapper.selectOne(doctorWrapper);

        Long actualDoctorId;
        String doctorName;

        if (doctorInfo != null) {
            // 找到了医生信息，使用 doctor_info 表的 ID
            actualDoctorId = doctorInfo.getId();
            // 查询医生姓名
            SysUser doctor = userMapper.selectById(doctorId);
            doctorName = doctor != null ? doctor.getRealName() : "未知医生";
        } else {
            // 没找到，可能传入的就是 doctorId，直接使用
            actualDoctorId = doctorId;
            SysUser doctor = userMapper.selectById(doctorId);
            doctorName = doctor != null ? doctor.getRealName() : "未知医生";
        }

        // 查询医生的所有评价
        List<ServiceEvaluation> evaluations = evaluationMapper.selectByDoctorId(actualDoctorId);

        DoctorSatisfactionVO vo = new DoctorSatisfactionVO();
        vo.setDoctorId(actualDoctorId);
        vo.setDoctorName(doctorName);
        vo.setEvaluationCount((long) evaluations.size());

        if (evaluations.isEmpty()) {
            vo.setSatisfactionRate(0.0);
        } else {
            // 计算满意度：(三项评分的平均值 / 5) × 100%
            double totalAvg = evaluations.stream()
                    .mapToDouble(e -> (e.getServiceScore() + e.getEnvironmentScore() + e.getAttitudeScore()) / 3.0)
                    .average()
                    .orElse(0.0);
            vo.setSatisfactionRate(totalAvg / 5.0 * 100.0);
        }

        return vo;
    }

    @Override
    public IPage<EvaluationDetailVO> listEvaluations(Integer current, Integer size,
                                                      Long doctorId, Long patientId,
                                                      String startDate, String endDate) {
        Page<EvaluationDetailVO> page = new Page<>(current, size);
        return evaluationMapper.selectEvaluationDetailPage(page, doctorId, patientId, startDate, endDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEvaluation(Long id) {
        ServiceEvaluation evaluation = evaluationMapper.selectById(id);
        if (evaluation == null) {
            throw new BusinessException("评价不存在");
        }

        // 逻辑删除
        evaluationMapper.deleteById(id);
        log.info("管理员删除了评价 {}", id);
    }
}
