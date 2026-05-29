package com.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 处方明细VO
 */
@Data
public class PrescriptionDetailVO {

    /**
     * 明细ID
     */
    private Long id;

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
     * 药品规格
     */
    private String specification;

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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
