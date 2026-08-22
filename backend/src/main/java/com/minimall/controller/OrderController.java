package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.OrderCreateRequest;
import com.minimall.dto.OrderDto;
import com.minimall.dto.OrderPayRequest;
import com.minimall.security.LoginUser;
import com.minimall.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 买家端订单接口（需登录）
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 从购物车创建订单 */
    @PostMapping
    public ApiResponse<OrderDto> create(@AuthenticationPrincipal LoginUser loginUser,
                                        @Valid @RequestBody OrderCreateRequest request) {
        return ApiResponse.success(orderService.create(loginUser.getId(), request));
    }

    /** 我的订单列表 */
    @GetMapping
    public ApiResponse<List<OrderDto>> list(@AuthenticationPrincipal LoginUser loginUser) {
        return ApiResponse.success(orderService.listByUser(loginUser.getId()));
    }

    /** 订单详情 */
    @GetMapping("/{id}")
    public ApiResponse<OrderDto> detail(@AuthenticationPrincipal LoginUser loginUser, @PathVariable Long id) {
        return ApiResponse.success(orderService.getByUser(loginUser.getId(), id));
    }

    /** 模拟支付 */
    @PostMapping("/{id}/pay")
    public ApiResponse<OrderDto> pay(@AuthenticationPrincipal LoginUser loginUser,
                                     @PathVariable Long id,
                                     @Valid @RequestBody OrderPayRequest request) {
        return ApiResponse.success(orderService.pay(loginUser.getId(), id, request.getPayMethod()));
    }

    /** 取消订单 */
    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderDto> cancel(@AuthenticationPrincipal LoginUser loginUser, @PathVariable Long id) {
        return ApiResponse.success(orderService.cancel(loginUser.getId(), id));
    }
}
