package com.minimall.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员修改订单状态请求
 */
@Data
public class OrderStatusRequest {

    /** 目标状态：SHIPPED / COMPLETED / CANCELLED */
    @NotBlank(message = "订单状态不能为空")
    private String status;
}
