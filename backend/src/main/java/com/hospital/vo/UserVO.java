package com.hospital.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息VO
 */
@Data
public class UserVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别（0-女 1-男）
     */
    private Integer gender;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 用户类型（1-患者 2-医生 3-管理员）
     */
    private Integer userType;

    /**
     * 账号状态（0-禁用 1-正常）
     */
    private Integer status;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 医生信息ID（仅医生用户有值）
     */
    private Long doctorId;

    /**
     * 科室ID（仅医生用户有值）
     */
    private Long departmentId;

    /**
     * 科室名称（仅医生用户有值）
     */
    private String departmentName;

    /**
     * 职称（仅医生用户有值）
     */
    private String title;

    /**
     * 专长（仅医生用户有值）
     */
    private String specialty;
}
