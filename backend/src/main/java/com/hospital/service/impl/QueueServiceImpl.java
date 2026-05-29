package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentQueue;
import com.hospital.entity.DoctorInfo;
import com.hospital.entity.SysUser;
import com.hospital.exception.BusinessException;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.mapper.AppointmentQueueMapper;
import com.hospital.mapper.DoctorInfoMapper;
import com.hospital.mapper.UserMapper;
import com.hospital.service.NotificationService;
import com.hospital.service.QueueService;
import com.hospital.vo.QueueVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 排队队列服务实现
 */
@Slf4j
@Service
public class QueueServiceImpl implements QueueService {

    @Autowired
    private AppointmentQueueMapper queueMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DoctorInfoMapper doctorInfoMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<QueueVO> getDoctorQueue(Long doctorId) {
        // 查询今天该医生的所有预约
        LambdaQueryWrapper<Appointment> appointmentWrapper = new LambdaQueryWrapper<>();
        appointmentWrapper.eq(Appointment::getDoctorId, doctorId)
                .eq(Appointment::getAppointmentDate, LocalDateTime.now().toLocalDate().toString())
                .eq(Appointment::getStatus, 1) // 已确认的预约
                .orderByAsc(Appointment::getTimeSlot);

        List<Appointment> appointments = appointmentMapper.selectList(appointmentWrapper);

        // 查询对应的队列信息
        return appointments.stream().map(appointment -> {
            QueueVO vo = new QueueVO();

            // 查询队列信息
            LambdaQueryWrapper<AppointmentQueue> queueWrapper = new LambdaQueryWrapper<>();
            queueWrapper.eq(AppointmentQueue::getAppointmentId, appointment.getId());
            AppointmentQueue queue = queueMapper.selectOne(queueWrapper);

            if (queue != null) {
                vo.setId(queue.getId());
                vo.setQueueNumber(queue.getQueueNumber());
                vo.setCallTime(queue.getCallTime());
                vo.setStatus(queue.getStatus());
                vo.setStatusName(getStatusName(queue.getStatus()));
            } else {
                // 如果没有队列记录，创建一个默认的
                vo.setStatus(1);
                vo.setStatusName("等待中");
            }

            vo.setAppointmentId(appointment.getId());
            vo.setPatientName(appointment.getPatientName());
            vo.setAppointmentDate(appointment.getAppointmentDate() != null ? appointment.getAppointmentDate().toString() : null);
            vo.setTimeSlot(appointment.getTimeSlot() != null ? appointment.getTimeSlot().toString() : null);

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void callQueue(Long queueId) {
        AppointmentQueue queue = queueMapper.selectById(queueId);
        if (queue == null) {
            throw new BusinessException("队列不存在");
        }

        if (queue.getStatus() != 1) {
            throw new BusinessException("该患者不在等待状态");
        }

        queue.setStatus(2); // 就诊中
        queue.setCallTime(LocalDateTime.now());
        queueMapper.updateById(queue);

        // 获取预约信息
        Appointment appointment = appointmentMapper.selectById(queue.getAppointmentId());
        if (appointment != null) {
            // 查询医生信息用于通知
            String doctorName = "医生";
            DoctorInfo doctorInfo = doctorInfoMapper.selectById(appointment.getDoctorId());
            if (doctorInfo != null) {
                SysUser doctor = userMapper.selectById(doctorInfo.getUserId());
                if (doctor != null) {
                    doctorName = doctor.getRealName();
                }
            }

            // 发送叫号通知
            String notificationTitle = "叫号通知";
            String notificationContent = String.format("请%s患者到%s医生诊室就诊，预约单号：%s",
                    appointment.getPatientName(),
                    doctorName,
                    appointment.getAppointmentNo());
            notificationService.createNotification(appointment.getPatientId(), notificationTitle, notificationContent, 3);
        }

        log.info("叫号成功: queueId={}", queueId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeQueue(Long queueId) {
        AppointmentQueue queue = queueMapper.selectById(queueId);
        if (queue == null) {
            throw new BusinessException("队列不存在");
        }

        if (queue.getStatus() != 2) {
            throw new BusinessException("该患者不在就诊状态");
        }

        queue.setStatus(3); // 已完成
        queueMapper.updateById(queue);

        // 更新预约状态为已完成
        Appointment appointment = appointmentMapper.selectById(queue.getAppointmentId());
        if (appointment != null) {
            appointment.setStatus(2); // 已就诊
            appointmentMapper.updateById(appointment);

            // 查询医生信息用于通知
            String doctorName = "医生";
            DoctorInfo doctorInfo = doctorInfoMapper.selectById(appointment.getDoctorId());
            if (doctorInfo != null) {
                SysUser doctor = userMapper.selectById(doctorInfo.getUserId());
                if (doctor != null) {
                    doctorName = doctor.getRealName();
                }
            }

            // 发送已就诊通知
            String notificationTitle = "就诊完成";
            String notificationContent = String.format("您在%s医生处的就诊已完成，预约单号：%s，请注意查看病历和处方",
                    doctorName,
                    appointment.getAppointmentNo());
            notificationService.createNotification(appointment.getPatientId(), notificationTitle, notificationContent, 3);
        }

        log.info("完成就诊: queueId={}", queueId);
    }

    private String getStatusName(Integer status) {
        switch (status) {
            case 1:
                return "等待中";
            case 2:
                return "就诊中";
            case 3:
                return "已完成";
            case 4:
                return "已过号";
            default:
                return "未知";
        }
    }
}
