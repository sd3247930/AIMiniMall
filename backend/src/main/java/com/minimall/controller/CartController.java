package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.CartAddRequest;
import com.minimall.dto.CartItemDto;
import com.minimall.dto.CartSummaryDto;
import com.minimall.dto.CartUpdateRequest;
import com.minimall.security.LoginUser;
import com.minimall.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车接口（需登录）
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /** 查看购物车 */
    @GetMapping
    public ApiResponse<CartSummaryDto> get(@AuthenticationPrincipal LoginUser loginUser) {
        return ApiResponse.success(cartService.getSummary(loginUser.getId()));
    }

    /** 加入购物车 */
    @PostMapping
    public ApiResponse<CartItemDto> add(@AuthenticationPrincipal LoginUser loginUser,
                                        @Valid @RequestBody CartAddRequest request) {
        return ApiResponse.success(cartService.add(loginUser.getId(), request.getProductId(), request.getQuantity()));
    }

    /** 修改数量 */
    @PutMapping("/{itemId}")
    public ApiResponse<CartItemDto> update(@AuthenticationPrincipal LoginUser loginUser,
                                           @PathVariable Long itemId,
                                           @Valid @RequestBody CartUpdateRequest request) {
        return ApiResponse.success(cartService.updateQuantity(loginUser.getId(), itemId, request.getQuantity()));
    }

    /** 删除条目 */
    @DeleteMapping("/{itemId}")
    public ApiResponse<Void> remove(@AuthenticationPrincipal LoginUser loginUser, @PathVariable Long itemId) {
        cartService.remove(loginUser.getId(), itemId);
        return ApiResponse.success();
    }

    /** 清空购物车 */
    @DeleteMapping
    public ApiResponse<Void> clear(@AuthenticationPrincipal LoginUser loginUser) {
        cartService.clear(loginUser.getId());
        return ApiResponse.success();
    }
}
