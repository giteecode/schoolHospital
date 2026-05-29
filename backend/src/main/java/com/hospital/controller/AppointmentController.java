package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.AppointmentDTO;
import com.hospital.exception.BusinessException;
import com.hospital.service.AppointmentService;
import com.hospital.utils.UserContext;
import com.hospital.vo.AppointmentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约挂号控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    /**
     * 创建预约（患者预约挂号）
     */
    @OperationLog("创建预约")
    @PostMapping
    public Result<Void> createAppointment(@Validated @RequestBody AppointmentDTO appointmentDTO) {
        appointmentService.createAppointment(appointmentDTO);
        return Result.success("预约成功");
    }

    /**
     * 取消预约
     */
    @OperationLog("取消预约")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelAppointment(@PathVariable Long id,
                                          @RequestBody AppointmentDTO appointmentDTO) {
        appointmentService.cancelAppointment(id, appointmentDTO.getCancelReason());
        return Result.success("取消预约成功");
    }

    /**
     * 根据ID查询预约
     */
    @GetMapping("/{id}")
    public Result<AppointmentVO> getAppointmentById(@PathVariable Long id) {
        AppointmentVO appointmentVO = appointmentService.getAppointmentById(id);
        return Result.success(appointmentVO);
    }

    /**
     * 分页查询预约列表
     */
    @GetMapping("/page")
    public Result<Page<AppointmentVO>> getAppointmentPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer status) {
        Page<AppointmentVO> page = appointmentService.getAppointmentPage(pageNum, pageSize, patientId, doctorId, status);
        return Result.success(page);
    }

    /**
     * 查询患者的预约列表
     */
    @GetMapping("/patient/{patientId}")
    public Result<List<AppointmentVO>> getPatientAppointments(@PathVariable Long patientId) {
        List<AppointmentVO> appointments = appointmentService.getPatientAppointments(patientId);
        return Result.success(appointments);
    }

    /**
     * 查询当前登录用户的预约列表
     */
    @GetMapping("/my")
    public Result<List<AppointmentVO>> getMyAppointments(@RequestParam(required = false) Integer status) {
        Long patientId = UserContext.getUserId();
        if (patientId == null) {
            throw new BusinessException("请先登录");
        }
        List<AppointmentVO> appointments = appointmentService.getPatientAppointmentsByStatus(patientId, status);
        return Result.success(appointments);
    }

    /**
     * 查询医生的预约列表
     */
    @GetMapping("/doctor/{doctorId}")
    public Result<Page<AppointmentVO>> getDoctorAppointments(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) String appointmentDate) {
        Page<AppointmentVO> page = appointmentService.getDoctorAppointmentsWithFilter(
                doctorId, pageNum, pageSize, status, patientName, appointmentDate);
        return Result.success(page);
    }

    /**
     * 完成就诊
     */
    @OperationLog("完成就诊")
    @PostMapping("/{id}/complete")
    public Result<Void> completeAppointment(@PathVariable Long id) {
        appointmentService.completeAppointment(id);
        return Result.success("完成就诊");
    }

    /**
     * 根据预约单号查询预约
     */
    @GetMapping("/no/{appointmentNo}")
    public Result<AppointmentVO> getAppointmentByNo(@PathVariable String appointmentNo) {
        AppointmentVO appointmentVO = appointmentService.getAppointmentByNo(appointmentNo);
        return Result.success(appointmentVO);
    }

    /**
     * 查询预约详情（包含患者详细信息）
     */
    @GetMapping("/{id}/detail")
    public Result<AppointmentVO> getAppointmentDetail(@PathVariable Long id) {
        AppointmentVO appointmentVO = appointmentService.getAppointmentById(id);
        return Result.success(appointmentVO);
    }
}
