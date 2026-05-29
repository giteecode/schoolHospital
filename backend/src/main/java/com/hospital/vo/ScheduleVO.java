package com.hospital.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 医生排班VO
 */
@Data
public class ScheduleVO {

    /**
     * 排班ID
     */
    private Long id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 科室ID
     */
    private Long departmentId;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 职称
     */
    private String title;

    /**
     * 排班日期
     */
    private LocalDate scheduleDate;

    /**
     * 时间段（1-上午 2-下午 3-晚上）
     */
    private Integer timeSlot;

    /**
     * 时间段名称
     */
    private String timeSlotName;

    /**
     * 总号源数
     */
    private Integer totalQuota;

    /**
     * 可用号源数
     */
    private Integer availableQuota;

    /**
     * 状态（0-停诊 1-正常）
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
