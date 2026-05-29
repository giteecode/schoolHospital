package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.ForgotPasswordDTO;
import com.hospital.dto.LoginDTO;
import com.hospital.dto.RegisterDTO;
import com.hospital.dto.SendVerifyCodeDTO;
import com.hospital.service.UserService;
import com.hospital.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @OperationLog("用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }

    /**
     * 用户注册
     */
    @OperationLog("用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success("注册成功");
    }

    /**
     * 用户登出
     */
    @OperationLog("用户登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout();
        return Result.success("登出成功");
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public Result<String> refreshToken(HttpServletRequest request) {
        String oldToken = request.getHeader("Authorization");
        if (oldToken != null && oldToken.startsWith("Bearer ")) {
            oldToken = oldToken.substring(7);
        }
        String newToken = userService.refreshToken(oldToken);
        return Result.success("Token刷新成功", newToken);
    }

    /**
     * 发送验证码（忘记密码）
     */
    @PostMapping("/send-verify-code")
    public Result<Void> sendVerifyCode(@Validated @RequestBody SendVerifyCodeDTO dto) {
        userService.sendVerifyCode(dto.getUsername(), dto.getEmail());
        return Result.success("验证码已发送到您的邮箱，请注意查收");
    }

    /**
     * 忘记密码 - 重置密码
     */
    @OperationLog("忘记密码重置")
    @PostMapping("/forgot-password")
    public Result<Void> forgotPassword(@Validated @RequestBody ForgotPasswordDTO dto) {
        userService.forgotPassword(dto.getUsername(), dto.getEmail(), dto.getVerifyCode(), dto.getNewPassword());
        return Result.success("密码重置成功，请使用新密码登录");
    }
}
