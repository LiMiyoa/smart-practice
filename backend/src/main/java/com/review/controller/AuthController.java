package com.review.controller;

import com.review.dto.ApiResponse;
import com.review.entity.User;
import com.review.service.UserService;
import com.review.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || password == null) {
            return ApiResponse.error("用户名和密码不能为空");
        }

        // 1. 从数据库查询用户
        User user = userService.findByUsername(username);
        if (user == null) {
            log.warn("用户不存在: {}", username);
            return ApiResponse.error("用户名或密码错误");
        }

        // 2. 验证密码 (BCrypt)
        if (!userService.verifyPassword(password, user.getPassword())) {
            log.warn("密码错误: {}", username);
            return ApiResponse.error("用户名或密码错误");
        }

        // 3. 生成 JWT Token
        String token = jwtUtil.generateToken(username);

        // 4. 返回结果
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        data.put("username", username);
        data.put("role", user.getRole() != null ? user.getRole() : "user");

        log.info("用户登录成功: {}", username);
        return ApiResponse.success(data);
    }

    @PostMapping("/logout")
    public ApiResponse<String> logout() {
        return ApiResponse.success("退出成功");
    }

    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.error("未登录");
        }
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ApiResponse.error("Token 无效");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("role", user.getRole());
        return ApiResponse.success(data);
    }

    @PostMapping("/register")
    public ApiResponse<String> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String email = request.get("email");

        if (username == null || password == null) {
            return ApiResponse.error("用户名和密码不能为空");
        }

        boolean success = userService.registerUser(username, password, email);
        if (success) {
            log.info("用户注册成功: {}", username);
            return ApiResponse.success("注册成功");
        } else {
            return ApiResponse.error("用户名已存在");
        }
    }
}