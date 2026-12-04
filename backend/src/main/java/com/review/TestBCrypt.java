package com.review;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestBCrypt {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成 "123456" 的加密密码
        String encoded = encoder.encode("123456");
        System.out.println("新密码: " + encoded);

        // 验证
        System.out.println("验证结果: " + encoder.matches("123456", encoded));
    }
}
