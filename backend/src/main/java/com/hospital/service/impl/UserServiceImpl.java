package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.ChangePasswordDTO;
import com.hospital.dto.LoginDTO;
import com.hospital.dto.RegisterDTO;
import com.hospital.dto.UserCreateDTO;
import com.hospital.dto.UserUpdateDTO;
import com.hospital.entity.Department;
import com.hospital.entity.DoctorInfo;
import com.hospital.entity.SysUser;
import com.hospital.entity.SysUserRole;
import com.hospital.exception.AuthException;
import com.hospital.exception.BusinessException;
import com.hospital.mapper.DepartmentMapper;
import com.hospital.mapper.DoctorInfoMapper;
import com.hospital.mapper.UserMapper;
import com.hospital.mapper.UserRoleMapper;
import com.hospital.service.EmailService;
import com.hospital.service.PermissionService;
import com.hospital.service.UserService;
import com.hospital.utils.JwtUtil;
import com.hospital.utils.RedisUtil;
import com.hospital.utils.UserContext;
import com.hospital.vo.LoginVO;
import com.hospital.vo.UserVO;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private DoctorInfoMapper doctorInfoMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername())
               .eq(SysUser::getUserType, loginDTO.getUserType());
        SysUser user = userMapper.selectOne(wrapper);

        // 验证用户是否存在
        if (user == null) {
            throw new AuthException("用户名或密码错误");
        }

        // 验证账号状态
        if (user.getStatus() == 0) {
            throw new AuthException("账号已被禁用，请联系管理员");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new AuthException("用户名或密码错误");
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), String.valueOf(user.getUserType()));

        // 将Token存入Redis，设置过期时间为7天
        redisUtil.set("token:" + user.getId(), token, 7 * 24 * 60 * 60);

        // 更新最后登录时间和IP
        user.setLastLoginTime(LocalDateTime.now());
        // TODO: 获取真实IP地址
        user.setLastLoginIp("127.0.0.1");
        userMapper.updateById(user);

        // 构建返回结果
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setUserType(user.getUserType());
        loginVO.setAvatar(user.getAvatar());

        // 如果是医生，查询医生信息和科室信息
        if (user.getUserType() == 2) {
            DoctorInfo doctorInfo = doctorInfoMapper.selectOne(
                new LambdaQueryWrapper<DoctorInfo>().eq(DoctorInfo::getUserId, user.getId())
            );
            if (doctorInfo != null) {
                loginVO.setDoctorId(doctorInfo.getId());

                // 查询科室信息
                Department department = departmentMapper.selectById(doctorInfo.getDepartmentId());
                if (department != null) {
                    loginVO.setDepartmentName(department.getDeptName());
                }
            }
        }

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
        return loginVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, registerDTO.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查手机号是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getPhone, registerDTO.getPhone());
        count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("手机号已被注册");
        }

        // 检查身份证号是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getIdCard, registerDTO.getIdCard());
        count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("身份证号已被注册");
        }

        // 创建用户
        SysUser user = new SysUser();
        BeanUtils.copyProperties(registerDTO, user);

        // 加密密码
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

        // 设置默认值
        user.setStatus(1);
        user.setAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");

        // 保存用户
        userMapper.insert(user);

        log.info("用户注册成功: username={}, userType={}", user.getUsername(), user.getUserType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserCreateDTO userCreateDTO) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, userCreateDTO.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查手机号是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getPhone, userCreateDTO.getPhone());
        count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("手机号已被注册");
        }

        // 检查身份证号是否已存在（如果提供了身份证号）
        if (StringUtils.hasText(userCreateDTO.getIdCard())) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getIdCard, userCreateDTO.getIdCard());
            count = userMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("身份证号已被注册");
            }
        }

        // 创建用户
        SysUser user = new SysUser();
        BeanUtils.copyProperties(userCreateDTO, user);

        // 加密密码（如果没有提供密码，默认为123456）
        String password = StringUtils.hasText(userCreateDTO.getPassword())
                ? userCreateDTO.getPassword()
                : "123456";
        user.setPassword(passwordEncoder.encode(password));

        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (!StringUtils.hasText(user.getAvatar())) {
            user.setAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");
        }

        // 保存用户
        userMapper.insert(user);

        log.info("管理员创建用户成功: username={}, userType={}", user.getUsername(), user.getUserType());
    }

    @Override
    public void logout() {
        // 从ThreadLocal获取当前用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new AuthException("未登录");
        }

        // 删除Redis中的Token
        redisUtil.delete("token:" + userId);

        log.info("用户登出成功: userId={}", userId);
    }

    @Override
    public String refreshToken(String oldToken) {
        // 验证旧Token
        if (!jwtUtil.validateToken(oldToken)) {
            throw new AuthException("Token无效或已过期");
        }

        // 解析旧Token
        Claims claims = jwtUtil.parseToken(oldToken);
        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        String userType = claims.get("userType", String.class);

        // 生成新Token
        String newToken = jwtUtil.generateToken(userId, username, userType);

        // 更新Redis中的Token
        redisUtil.set("token:" + userId, newToken, 7 * 24 * 60 * 60);

        log.info("Token刷新成功: userId={}", userId);
        return newToken;
    }

    @Override
    public Page<UserVO> getUserPage(Integer pageNum, Integer pageSize, Integer userType, Integer status, String keyword) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        // 按用户类型筛选
        if (userType != null) {
            wrapper.eq(SysUser::getUserType, userType);
        }

        // 按状态筛选
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }

        // 关键词搜索（用户名、姓名、手机号）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }

        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> userPage = userMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<UserVO> voList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserUpdateDTO userUpdateDTO) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查手机号是否被其他用户使用（仅当手机号不为空且发生变化时）
        if (StringUtils.hasText(userUpdateDTO.getPhone()) &&
            !user.getPhone().equals(userUpdateDTO.getPhone())) {
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getPhone, userUpdateDTO.getPhone())
                   .ne(SysUser::getId, id);
            Long count = userMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("手机号已被其他用户使用");
            }
        }

        // 更新用户信息（只复制非空字段）
        if (StringUtils.hasText(userUpdateDTO.getRealName())) {
            user.setRealName(userUpdateDTO.getRealName());
        }
        if (StringUtils.hasText(userUpdateDTO.getPhone())) {
            user.setPhone(userUpdateDTO.getPhone());
        }
        if (StringUtils.hasText(userUpdateDTO.getEmail())) {
            user.setEmail(userUpdateDTO.getEmail());
        }
        if (userUpdateDTO.getGender() != null) {
            user.setGender(userUpdateDTO.getGender());
        }
        if (StringUtils.hasText(userUpdateDTO.getIdCard())) {
            user.setIdCard(userUpdateDTO.getIdCard());
        }
        if (StringUtils.hasText(userUpdateDTO.getAvatar())) {
            user.setAvatar(userUpdateDTO.getAvatar());
        }
        if (userUpdateDTO.getStatus() != null) {
            user.setStatus(userUpdateDTO.getStatus());
        }

        userMapper.updateById(user);

        log.info("更新用户信息成功: userId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleUserStatus(Long id, Integer status) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不能禁用自己
        Long currentUserId = UserContext.getUserId();
        if (id.equals(currentUserId)) {
            throw new BusinessException("不能禁用自己的账号");
        }

        // 更新状态
        user.setStatus(status);
        userMapper.updateById(user);

        // 如果是禁用操作，删除Redis中的Token
        if (status == 0) {
            redisUtil.delete("token:" + id);
        }

        log.info("切换用户状态成功: userId={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 重置密码为123456
        String newPassword = passwordEncoder.encode("123456");
        user.setPassword(newPassword);
        userMapper.updateById(user);

        // 删除Redis中的Token，强制用户重新登录
        redisUtil.delete("token:" + id);

        log.info("重置用户密码成功: userId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 1. 删除用户的所有角色关联
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        userRoleMapper.delete(wrapper);

        // 2. 批量插入新的用户角色关联
        if (!CollectionUtils.isEmpty(roleIds)) {
            List<SysUserRole> list = roleIds.stream()
                    .map(roleId -> {
                        SysUserRole ur = new SysUserRole();
                        ur.setUserId(userId);
                        ur.setRoleId(roleId);
                        return ur;
                    })
                    .collect(Collectors.toList());

            // 批量插入
            list.forEach(userRoleMapper::insert);
        }

        // 3. 清除用户的权限缓存
        permissionService.clearUserPermissionCache(userId);

        log.info("为用户分配角色成功: userId={}, roleIds={}", userId, roleIds);
    }

    @Override
    public List<Long> getUserRoles(Long userId) {
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        List<SysUserRole> userRoles = userRoleMapper.selectList(wrapper);
        return userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordDTO changePasswordDTO) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }

        // 验证新密码不能与旧密码相同
        if (changePasswordDTO.getOldPassword().equals(changePasswordDTO.getNewPassword())) {
            throw new BusinessException("新密码不能与旧密码相同");
        }

        // 更新密码
        String newPassword = passwordEncoder.encode(changePasswordDTO.getNewPassword());
        user.setPassword(newPassword);
        userMapper.updateById(user);

        // 删除Redis中的Token，强制用户重新登录
        redisUtil.delete("token:" + userId);

        log.info("修改密码成功: userId={}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不能删除自己
        Long currentUserId = UserContext.getUserId();
        if (id.equals(currentUserId)) {
            throw new BusinessException("不能删除自己的账号");
        }

        // 如果是医生用户，先删除医生信息表中的数据
        if (user.getUserType() == 2) {
            LambdaQueryWrapper<DoctorInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DoctorInfo::getUserId, id);
            DoctorInfo doctorInfo = doctorInfoMapper.selectOne(wrapper);
            if (doctorInfo != null) {
                doctorInfoMapper.deleteById(doctorInfo.getId());
                log.info("删除医生信息成功，医生ID：{}", doctorInfo.getId());
            }
        }

        // 删除用户角色关联
        LambdaQueryWrapper<SysUserRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(SysUserRole::getUserId, id);
        userRoleMapper.delete(roleWrapper);

        // 删除用户
        userMapper.deleteById(id);

        // 删除Redis中的Token
        redisUtil.delete("token:" + id);

        // 清除用户的权限缓存
        permissionService.clearUserPermissionCache(id);

        log.info("删除用户成功: userId={}, userType={}", id, user.getUserType());
    }

    @Override
    public void sendVerifyCode(String username, String email) {
        // 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(wrapper);

        // 验证用户是否存在
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证邮箱是否匹配
        if (!email.equals(user.getEmail())) {
            throw new BusinessException("邮箱与用户名不匹配");
        }

        // 生成6位随机验证码
        String verifyCode = String.format("%06d", (int) (Math.random() * 1000000));

        // 将验证码存入Redis，有效期5分钟
        String redisKey = "verify_code:" + username + ":" + email;
        redisUtil.set(redisKey, verifyCode, 5 * 60);

        // 发送验证码邮件
        try {
            emailService.sendVerifyCodeEmail(email, verifyCode);
            log.info("发送验证码邮件成功: username={}, email={}", username, email);
        } catch (Exception e) {
            log.error("发送验证码邮件失败: username={}, email={}", username, email, e);
            throw new BusinessException("验证码发送失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotPassword(String username, String email, String verifyCode, String newPassword) {
        // 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(wrapper);

        // 验证用户是否存在
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证邮箱是否匹配
        if (!email.equals(user.getEmail())) {
            throw new BusinessException("邮箱与用户名不匹配");
        }

        // 验证验证码
        String redisKey = "verify_code:" + username + ":" + email;
        String cachedCode = (String) redisUtil.get(redisKey);

        if (cachedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }

        if (!verifyCode.equals(cachedCode)) {
            throw new BusinessException("验证码错误");
        }

        // 更新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);
        userMapper.updateById(user);

        // 删除验证码
        redisUtil.delete(redisKey);

        // 删除Redis中的Token，强制用户重新登录
        redisUtil.delete("token:" + user.getId());

        log.info("忘记密码重置成功: username={}", username);
    }

    /**
     * 转换为VO
     */
    private UserVO convertToVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        // 如果是医生用户，查询并填充医生信息
        if (user.getUserType() == 2) {
            DoctorInfo doctorInfo = doctorInfoMapper.selectOne(
                new LambdaQueryWrapper<DoctorInfo>().eq(DoctorInfo::getUserId, user.getId())
            );
            if (doctorInfo != null) {
                vo.setDoctorId(doctorInfo.getId());
                vo.setDepartmentId(doctorInfo.getDepartmentId());
                vo.setTitle(doctorInfo.getTitle());
                vo.setSpecialty(doctorInfo.getSpecialty());

                // 查询科室名称
                Department department = departmentMapper.selectById(doctorInfo.getDepartmentId());
                if (department != null) {
                    vo.setDepartmentName(department.getDeptName());
                }
            }
        }

        return vo;
    }
}
