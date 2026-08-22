package com.minimall.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 业务异常：携带 HTTP 状态码与提示信息，由全局异常处理器统一转换
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /** 默认按 400 参数/业务错误处理 */
    public BusinessException(String message) {
        this(HttpStatus.BAD_REQUEST, message);
    }
}
