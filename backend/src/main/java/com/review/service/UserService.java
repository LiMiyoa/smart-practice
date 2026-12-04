package com.review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.review.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);
    boolean verifyPassword(String rawPassword, String encodedPassword);
    boolean registerUser(String username, String password, String email);
}
