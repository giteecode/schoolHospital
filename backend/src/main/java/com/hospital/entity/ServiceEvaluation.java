package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 服务评价实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("service_evaluation")
public class ServiceEvaluation extends BaseEntity {

    /**
     * 预约ID
     */
    @NotNull(message = "预约ID不能为空")
    private Long appointmentId;

    /**
     * 患者ID
     */
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    /**
     * 医生ID
     */
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    /**
     * 服务评分（1-5分）
     */
    @NotNull(message = "服务评分不能为空")
    @Min(value = 1, message = "评分最小为1分")
    @Max(value = 5, message = "评分最大为5分")
    private Integer serviceScore;

    /**
     * 环境评分（1-5分）
     */
    @NotNull(message = "环境评分不能为空")
    @Min(value = 1, message = "评分最小为1分")
    @Max(value = 5, message = "评分最大为5分")
    private Integer environmentScore;

    /**
     * 态度评分（1-5分）
     */
    @NotNull(message = "态度评分不能为空")
    @Min(value = 1, message = "评分最小为1分")
    @Max(value = 5, message = "评分最大为5分")
    private Integer attitudeScore;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 逻辑删除标记（0-未删除 1-已删除）
     */
    //@TableLogic
    private Integer deleted;
}
