package com.minimall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 分类新增/修改请求
 */
@Data
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称最长 50 个字符")
    private String name;

    /** 排序值，越小越靠前 */
    private Integer sort;

    /** 是否启用 */
    private Boolean status;
}
