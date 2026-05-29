package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.AppointmentDTO;
import com.hospital.vo.AppointmentVO;

import java.util.List;

/**
 * 预约挂号服务接口
 */
public interface AppointmentService {

    /**
     * 创建预约（患者预约挂号）
     */
    void createAppointment(AppointmentDTO appointmentDTO);

    /**
     * 取消预约
     */
    void cancelAppointment(Long id, String cancelReason);

    /**
     * 根据ID查询预约
     */
    AppointmentVO getAppointmentById(Long id);

    /**
     * 分页查询预约列表
     */
    Page<AppointmentVO> getAppointmentPage(Integer pageNum, Integer pageSize, Long patientId, Long doctorId, Integer status);

    /**
     * 查询患者的预约列表
     */
    List<AppointmentVO> getPatientAppointments(Long patientId);

    /**
     * 查询患者的预约列表（按状态筛选）
     */
    List<AppointmentVO> getPatientAppointmentsByStatus(Long patientId, Integer status);

    /**
     * 查询医生的预约列表
     */
    List<AppointmentVO> getDoctorAppointments(Long doctorId);

    /**
     * 查询医生的预约列表（带筛选和分页）
     */
    Page<AppointmentVO> getDoctorAppointmentsWithFilter(Long doctorId, Integer pageNum, Integer pageSize,
                                                        Integer status, String patientName, String appointmentDate);

    /**
     * 完成就诊
     */
    void completeAppointment(Long id);

    /**
     * 根据预约单号查询预约
     */
    AppointmentVO getAppointmentByNo(String appointmentNo);
}
