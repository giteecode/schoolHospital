package com.hospital.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;

/**
 * 用户更新DTO
 */
@Data
public class UserUpdateDTO {

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 性别（0-女 1-男）
     */
    private Integer gender;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 出生日期
     */
    private String birthDate;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 账号状态（0-禁用 1-正常）
     */
    private Integer status;
}
