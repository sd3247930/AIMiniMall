package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.DashboardDto;
import com.minimall.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端控制台接口（需 ADMIN 角色）
 */
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminService adminService;

    @GetMapping
    public ApiResponse<DashboardDto> dashboard() {
        return ApiResponse.success(adminService.dashboard());
    }
}
