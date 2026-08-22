package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.AuthResponse;
import com.minimall.dto.LoginRequest;
import com.minimall.dto.RegisterRequest;
import com.minimall.dto.UserDto;
import com.minimall.security.LoginUser;
import com.minimall.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口：注册 / 登录 / 当前用户
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 注册（成功后自动登录） */
    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    /** 登录 */
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/me")
    public ApiResponse<UserDto> me(@AuthenticationPrincipal LoginUser loginUser) {
        return ApiResponse.success(authService.getCurrentUser(loginUser.getId()));
    }
}
