package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.ScheduleDTO;
import com.hospital.service.DoctorScheduleService;
import com.hospital.vo.ScheduleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 医生排班管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/schedule")
public class DoctorScheduleController {

    @Autowired
    private DoctorScheduleService scheduleService;

    /**
     * 创建排班
     */
    @OperationLog("创建医生排班")
    @PostMapping
    public Result<Void> createSchedule(@Validated @RequestBody ScheduleDTO scheduleDTO) {
        scheduleService.createSchedule(scheduleDTO);
        return Result.success("创建排班成功");
    }

    /**
     * 更新排班
     */
    @OperationLog("更新医生排班")
    @PutMapping("/{id}")
    public Result<Void> updateSchedule(@PathVariable Long id,
                                       @Validated @RequestBody ScheduleDTO scheduleDTO) {
        scheduleService.updateSchedule(id, scheduleDTO);
        return Result.success("更新排班成功");
    }

    /**
     * 删除排班
     */
    @OperationLog("删除医生排班")
    @DeleteMapping("/{id}")
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return Result.success("删除排班成功");
    }

    /**
     * 根据ID查询排班
     */
    @GetMapping("/{id}")
    public Result<ScheduleVO> getScheduleById(@PathVariable Long id) {
        ScheduleVO scheduleVO = scheduleService.getScheduleById(id);
        return Result.success(scheduleVO);
    }

    /**
     * 分页查询排班列表
     */
    @GetMapping("/page")
    public Result<Page<ScheduleVO>> getSchedulePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<ScheduleVO> page = scheduleService.getSchedulePage(pageNum, pageSize, doctorId, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 查询医生在指定日期范围内的排班
     */
    @GetMapping("/doctor/{doctorId}")
    public Result<List<ScheduleVO>> getDoctorScheduleByDateRange(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<ScheduleVO> schedules = scheduleService.getDoctorScheduleByDateRange(doctorId, startDate, endDate);
        return Result.success(schedules);
    }

    /**
     * 查询指定日期和时间段的可用排班
     */
    @GetMapping("/available")
    public Result<List<ScheduleVO>> getAvailableSchedules(
            @RequestParam Long departmentId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleDate,
            @RequestParam(required = false) Integer timeSlot) {
        List<ScheduleVO> schedules = scheduleService.getAvailableSchedules(departmentId, scheduleDate, timeSlot);
        return Result.success(schedules);
    }

    /**
     * 同步Redis号源到数据库
     */
    @OperationLog("同步排班号源")
    @PostMapping("/{id}/sync")
    public Result<Void> syncQuotaFromRedis(@PathVariable Long id) {
        scheduleService.syncQuotaFromRedis(id);
        return Result.success("同步号源成功");
    }
}
