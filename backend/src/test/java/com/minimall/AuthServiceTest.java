package com.minimall;

import com.minimall.common.BusinessException;
import com.minimall.dto.AuthResponse;
import com.minimall.dto.LoginRequest;
import com.minimall.dto.RegisterRequest;
import com.minimall.entity.User;
import com.minimall.repository.UserRepository;
import com.minimall.security.JwtUtil;
import com.minimall.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 认证服务单元测试：注册、登录、密码校验、重名与错误密码
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    // 用例：注册成功返回 Token，密码 BCrypt 加密，角色为 USER
    void 注册成功自动登录() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$encrypted");
        when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("123456");
        request.setNickname("爱丽丝");

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("alice", response.getUser().getUsername());
        assertEquals("USER", response.getUser().getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    // 用例：用户名已存在注册抛冲突异常
    void 重名注册被拒绝() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("123456");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(request));
        assertEquals(409, ex.getStatus().value());
    }

    @Test
    // 用例：正确密码登录成功返回 Token
    void 登录成功() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setPassword("$2a$10$encrypted");
        user.setRole("USER");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "$2a$10$encrypted")).thenReturn(true);
        when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

        LoginRequest request = new LoginRequest();
        request.setUsername("alice");
        request.setPassword("123456");

        AuthResponse response = authService.login(request);
        assertEquals("jwt-token", response.getToken());
    }

    @Test
    // 用例：密码错误抛 401
    void 密码错误被拒绝() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("$2a$10$encrypted");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "$2a$10$encrypted")).thenReturn(false);

        LoginRequest request = new LoginRequest();
        request.setUsername("alice");
        request.setPassword("wrong");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertEquals(401, ex.getStatus().value());
    }
}
