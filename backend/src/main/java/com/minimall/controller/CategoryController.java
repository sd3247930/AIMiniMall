package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.dto.CategoryDto;
import com.minimall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 买家端分类接口（公开）
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<List<CategoryDto>> list() {
        return ApiResponse.success(categoryService.list());
    }
}
