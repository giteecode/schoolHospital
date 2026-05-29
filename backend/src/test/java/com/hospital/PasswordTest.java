package com.hospital;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成admin123的哈希
        String admin123 = encoder.encode("admin123");
        System.out.println("admin123: " + admin123);

        // 生成doctor123的哈希
        String doctor123 = encoder.encode("doctor123");
        System.out.println("doctor123: " + doctor123);

        // 生成patient123的哈希
        String patient123 = encoder.encode("patient123");
        System.out.println("patient123: " + patient123);

        // 验证
        System.out.println("\n验证admin123: " + encoder.matches("admin123", admin123));
        System.out.println("验证doctor123: " + encoder.matches("doctor123", doctor123));
        System.out.println("验证patient123: " + encoder.matches("patient123", patient123));
    }
}
