package com.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 处方VO
 */
@Data
public class PrescriptionVO {

    /**
     * 处方ID
     */
    private Long id;

    /**
     * 处方编号
     */
    private String prescriptionNo;

    /**
     * 病历ID
     */
    private Long medicalRecordId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 处方类型（1-西药 2-中药）
     */
    private Integer prescriptionType;

    /**
     * 处方类型名称
     */
    private String prescriptionTypeName;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态（1-待缴费 2-已缴费 3-已取药）
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 处方明细列表
     */
    private List<PrescriptionDetailVO> details;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
