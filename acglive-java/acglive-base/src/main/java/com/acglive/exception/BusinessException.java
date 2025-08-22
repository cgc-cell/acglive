package com.acglive.exception;

import lombok.Getter;
import com.acglive.common.HttpStatusCode;

/**
 * @author cgc
 * @date 2024/11/24
 * @description: 自定义异常类
 */
@Getter
public class BusinessException extends RuntimeException {
    /**
     * 错误码
     */
    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(HttpStatusCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(HttpStatusCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }
}
