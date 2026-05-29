package com.hospital.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 等待队列VO
 */
@Data
public class WaitingQueueVO {

    /**
     * 预约ID
     */
    private Long appointmentId;

    /**
     * 预约编号
     */
    private String appointmentNo;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 患者手机号
     */
    private String patientPhone;

    /**
     * 患者身份证号
     */
    private String patientIdCard;

    /**
     * 患者年龄
     */
    private Integer patientAge;

    /**
     * 患者性别
     */
    private String patientGender;

    /**
     * 患者头像
     */
    private String patientAvatar;

    /**
     * 预约日期
     */
    private LocalDate appointmentDate;

    /**
     * 时间段（1-上午 2-下午 3-晚上）
     */
    private Integer timeSlot;

    /**
     * 时间段名称
     */
    private String timeSlotName;

    /**
     * 预约时间（具体时间）
     */
    private String appointmentTime;

    /**
     * 排队号
     */
    private Integer queueNumber;

    /**
     * 状态（1-待就诊 2-就诊中）
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 病情描述
     */
    private String symptomDescription;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
