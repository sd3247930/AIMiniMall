package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.OrderDto;
import com.minimall.dto.OrderStatusRequest;
import com.minimall.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端订单接口（需 ADMIN 角色）
 */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /** 订单管理列表，可按状态过滤 */
    @GetMapping
    public ApiResponse<Page<OrderDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(orderService.adminPage(status, keyword, page, size));
    }

    /** 修改订单状态（发货 / 完成 / 取消） */
    @PutMapping("/{id}/status")
    public ApiResponse<OrderDto> updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return ApiResponse.success(orderService.adminUpdateStatus(id, request.getStatus()));
    }
}
