package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.ScheduleDTO;
import com.hospital.vo.ScheduleVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 医生排班服务接口
 */
public interface DoctorScheduleService {

    /**
     * 创建排班
     */
    void createSchedule(ScheduleDTO scheduleDTO);

    /**
     * 更新排班
     */
    void updateSchedule(Long id, ScheduleDTO scheduleDTO);

    /**
     * 删除排班
     */
    void deleteSchedule(Long id);

    /**
     * 根据ID查询排班
     */
    ScheduleVO getScheduleById(Long id);

    /**
     * 分页查询排班列表
     */
    Page<ScheduleVO> getSchedulePage(Integer pageNum, Integer pageSize, Long doctorId, LocalDate startDate, LocalDate endDate);

    /**
     * 查询医生在指定日期范围内的排班
     */
    List<ScheduleVO> getDoctorScheduleByDateRange(Long doctorId, LocalDate startDate, LocalDate endDate);

    /**
     * 查询指定日期和时间段的可用排班
     */
    List<ScheduleVO> getAvailableSchedules(Long departmentId, LocalDate scheduleDate, Integer timeSlot);

    /**
     * 减少可用号源（使用Redis原子操作）
     */
    boolean decreaseAvailableQuota(Long scheduleId);

    /**
     * 增加可用号源（取消预约时使用）
     */
    void increaseAvailableQuota(Long scheduleId);

    /**
     * 同步Redis号源到数据库
     */
    void syncQuotaFromRedis(Long scheduleId);
}
