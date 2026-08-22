package com.minimall.service;

import com.minimall.common.BusinessException;
import com.minimall.dto.*;
import com.minimall.entity.User;
import com.minimall.repository.UserRepository;
import com.minimall.security.JwtUtil;
import com.minimall.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务：注册、登录、获取当前用户
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** 注册（注册成功后自动登录，返回 Token） */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() == null || request.getNickname().isBlank()
                ? request.getUsername() : request.getNickname());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setRole("USER");
        userRepository.save(user);
        return buildAuthResponse(user);
    }

    /** 登录：校验用户名密码，签发 JWT */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return buildAuthResponse(user);
    }

    /** 根据用户 ID 返回最新用户信息 */
    @Transactional(readOnly = true)
    public UserDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "用户不存在或已注销"));
        return UserDto.from(user);
    }

    /** 生成 Token 与用户信息 */
    private AuthResponse buildAuthResponse(User user) {
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getPassword(), user.getRole());
        return new AuthResponse(jwtUtil.generateToken(loginUser), UserDto.from(user));
    }
}
