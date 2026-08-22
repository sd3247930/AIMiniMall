package com.minimall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录/注册成功响应：Token + 用户信息
 */
@Data
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private UserDto user;
}
