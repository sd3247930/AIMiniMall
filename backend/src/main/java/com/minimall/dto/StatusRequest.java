package com.minimall.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 商品上下架请求
 */
@Data
public class StatusRequest {

    @NotNull(message = "状态不能为空")
    private Boolean status;
}
