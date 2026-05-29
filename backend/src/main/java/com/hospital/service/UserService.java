package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.ChangePasswordDTO;
import com.hospital.dto.LoginDTO;
import com.hospital.dto.RegisterDTO;
import com.hospital.dto.UserCreateDTO;
import com.hospital.dto.UserUpdateDTO;
import com.hospital.vo.LoginVO;
import com.hospital.vo.UserVO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);

    /**
     * 创建用户（管理员）
     */
    void createUser(UserCreateDTO userCreateDTO);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 刷新Token
     */
    String refreshToken(String oldToken);

    /**
     * 分页查询用户列表
     */
    Page<UserVO> getUserPage(Integer pageNum, Integer pageSize, Integer userType, Integer status, String keyword);

    /**
     * 根据ID查询用户
     */
    UserVO getUserById(Long id);

    /**
     * 更新用户信息
     */
    void updateUser(Long id, UserUpdateDTO userUpdateDTO);

    /**
     * 切换用户状态
     */
    void toggleUserStatus(Long id, Integer status);

    /**
     * 重置用户密码
     */
    void resetPassword(Long id);

    /**
     * 为用户分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户的角色ID列表
     */
    List<Long> getUserRoles(Long userId);

    /**
     * 修改密码
     */
    void changePassword(Long userId, ChangePasswordDTO changePasswordDTO);

    /**
     * 删除用户（物理删除，如果是医生角色会级联删除医生表数据）
     */
    void deleteUser(Long id);

    /**
     * 发送验证码（用于忘记密码）
     */
    void sendVerifyCode(String username, String email);

    /**
     * 忘记密码 - 重置密码
     */
    void forgotPassword(String username, String email, String verifyCode, String newPassword);
}
