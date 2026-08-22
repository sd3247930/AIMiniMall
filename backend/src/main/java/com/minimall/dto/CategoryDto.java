package com.minimall.dto;

import com.minimall.entity.Category;
import lombok.Data;

/**
 * 分类信息响应
 */
@Data
public class CategoryDto {

    private Long id;
    private String name;
    private Integer sort;
    private Boolean status;

    public static CategoryDto from(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setSort(category.getSort());
        dto.setStatus(category.getStatus());
        return dto;
    }
}
