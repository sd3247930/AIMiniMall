package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.MemberLevelDto;
import com.minimall.dto.UserDto;
import com.minimall.security.LoginUser;
import com.minimall.service.AuthService;
import com.minimall.util.MemberTier;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 会员接口：等级规则（公开）与我的会员信息（需登录）
 */
@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final AuthService authService;

    /** 会员等级规则列表（公开，供会员中心页展示） */
    @GetMapping("/levels")
    public ApiResponse<List<MemberLevelDto>> levels() {
        return ApiResponse.success(MemberTier.allLevels().stream()
                .map(MemberLevelDto::of)
                .toList());
    }

    /** 当前用户会员信息 */
    @GetMapping("/me")
    public ApiResponse<UserDto> me(@AuthenticationPrincipal LoginUser loginUser) {
        return ApiResponse.success(authService.getCurrentUser(loginUser.getId()));
    }
}
