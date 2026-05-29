package com.hospital.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 医生排班DTO
 */
@Data
public class ScheduleDTO {

    /**
     * 医生ID
     */
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    /**
     * 排班日期
     */
    @NotNull(message = "排班日期不能为空")
    private LocalDate scheduleDate;

    /**
     * 时间段（1-上午 2-下午 3-晚上）
     */
    @NotNull(message = "时间段不能为空")
    private Integer timeSlot;

    /**
     * 总号源数
     */
    @NotNull(message = "总号源数不能为空")
    private Integer totalQuota;

    /**
     * 状态（0-停诊 1-正常）
     */
    private Integer status;
}
