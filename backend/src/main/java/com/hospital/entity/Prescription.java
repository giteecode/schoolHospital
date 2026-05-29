package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 处方实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prescription")
public class Prescription extends BaseEntity {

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
     * 医生ID
     */
    private Long doctorId;

    /**
     * 处方类型（1-西药 2-中药）
     */
    private Integer prescriptionType;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态（1-待缴费 2-已缴费 3-已取药）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
