package com.hospital.interceptor;

import com.hospital.exception.AuthException;
import com.hospital.utils.JwtUtil;
import com.hospital.utils.RedisUtil;
import com.hospital.utils.UserContext;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行OPTIONS请求（CORS预检请求）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头获取Token
        String token = request.getHeader("Authorization");
        
        if (!StringUtils.hasText(token)) {
            throw new AuthException("未登录，请先登录");
        }

        // 去除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            throw new AuthException("Token无效或已过期");
        }

        // 解析Token
        Claims claims = jwtUtil.parseToken(token);
        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        String userTypeStr = claims.get("userType", String.class);
        Integer userType = userTypeStr != null ? Integer.parseInt(userTypeStr) : null;

        // 验证Redis中的Token
        String redisToken = (String) redisUtil.get("token:" + userId);
        if (!token.equals(redisToken)) {
            throw new AuthException("Token已失效，请重新登录");
        }

        // 将用户信息存入ThreadLocal
        UserContext.setUserId(userId);
        UserContext.setUsername(username);
        UserContext.setUserType(userType);
        // 保持兼容性，role字段也设置
        if (userType != null) {
            UserContext.setRole(String.valueOf(userType));
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清除ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
}
