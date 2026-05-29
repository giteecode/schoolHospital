package com.hospital.utils;

/**
 * 用户上下文工具类
 * 使用ThreadLocal存储当前登录用户信息
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();
    private static final ThreadLocal<Integer> USER_TYPE = new ThreadLocal<>();

    /**
     * 设置用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /**
     * 设置用户名
     */
    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    /**
     * 获取用户名
     */
    public static String getUsername() {
        return USERNAME.get();
    }

    /**
     * 设置角色
     */
    public static void setRole(String role) {
        ROLE.set(role);
    }

    /**
     * 获取角色
     */
    public static String getRole() {
        return ROLE.get();
    }

    /**
     * 设置用户类型
     */
    public static void setUserType(Integer userType) {
        USER_TYPE.set(userType);
    }

    /**
     * 获取用户类型
     */
    public static Integer getUserType() {
        return USER_TYPE.get();
    }

    /**
     * 清除上下文
     */
    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
        ROLE.remove();
        USER_TYPE.remove();
    }
}
