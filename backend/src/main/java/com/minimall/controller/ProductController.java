package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.ProductDto;
import com.minimall.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端商品接口（公开）
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** 商品分页列表：支持关键词搜索与分类筛选（仅上架商品） */
    @GetMapping
    public ApiResponse<Page<ProductDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        return ApiResponse.success(productService.page(page, size, keyword, categoryId, true));
    }

    /** 商品详情 */
    @GetMapping("/{id}")
    public ApiResponse<ProductDto> detail(@PathVariable Long id) {
        return ApiResponse.success(productService.getById(id));
    }
}
