package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 处方明细实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prescription_detail")
public class PrescriptionDetail extends BaseEntity {

    /**
     * 处方ID
     */
    private Long prescriptionId;

    /**
     * 药品ID
     */
    private Long medicineId;

    /**
     * 药品名称
     */
    private String medicineName;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 单位
     */
    private String unit;

    /**
     * 用法用量
     */
    private String dosage;

    /**
     * 频次
     */
    private String frequency;

    /**
     * 疗程
     */
    private String duration;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计
     */
    private BigDecimal totalPrice;
}
