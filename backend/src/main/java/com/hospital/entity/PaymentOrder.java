package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单实体类
 */
@Data
@TableName("payment_order")
public class PaymentOrder {

    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订单类型：1-挂号费，2-药费，3-检查费，4-住院费
     */
    private Integer orderType;

    /**
     * 关联业务ID
     */
    private Long relatedId;

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 支付方式：1-支付宝，2-微信
     */
    private Integer paymentMethod;

    /**
     * 支付状态：0-待支付，1-已支付，2-已退款，3-已关闭
     */
    private Integer paymentStatus;

    /**
     * 支付时间
     */
    private LocalDateTime payTime;

    /**
     * 逻辑删除
     */
    //@TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
