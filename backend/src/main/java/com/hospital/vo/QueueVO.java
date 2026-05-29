package com.hospital.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 排队队列VO
 */
@Data
public class QueueVO {

    /**
     * 队列ID
     */
    private Long id;

    /**
     * 预约ID
     */
    private Long appointmentId;

    /**
     * 队列号
     */
    private Integer queueNumber;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 预约日期
     */
    private String appointmentDate;

    /**
     * 时间段
     */
    private String timeSlot;

    /**
     * 叫号时间
     */
    private LocalDateTime callTime;

    /**
     * 状态（1-等待中 2-就诊中 3-已完成 4-已过号）
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;
}
