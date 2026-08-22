package com.minimall.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 模拟支付请求
 */
@Data
public class OrderPayRequest {

    /** 支付方式：ALIPAY / WECHAT / CARD / BALANCE */
    @NotBlank(message = "请选择支付方式")
    private String payMethod;
}
