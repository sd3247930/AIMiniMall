package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.ProductDto;
import com.minimall.dto.ProductRequest;
import com.minimall.dto.StatusRequest;
import com.minimall.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端商品接口（需 ADMIN 角色）
 */
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    /** 商品管理列表（含下架商品） */
    @GetMapping
    public ApiResponse<Page<ProductDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        return ApiResponse.success(productService.page(page, size, keyword, categoryId, null));
    }

    /** 新增商品 */
    @PostMapping
    public ApiResponse<ProductDto> create(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.success(productService.create(request));
    }

    /** 修改商品 */
    @PutMapping("/{id}")
    public ApiResponse<ProductDto> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ApiResponse.success(productService.update(id, request));
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.success();
    }

    /** 上下架 */
    @PutMapping("/{id}/status")
    public ApiResponse<ProductDto> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return ApiResponse.success(productService.updateStatus(id, request.getStatus()));
    }
}
