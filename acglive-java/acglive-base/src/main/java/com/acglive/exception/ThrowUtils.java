package com.acglive.exception;

import com.acglive.common.HttpStatusCode;

/**
 * @author cgc
 * @date 2024/11/24
 * @description: 抛异常工具类
 */
public class ThrowUtils {
    /**
     * 条件成立则抛异常
     *
     * @param condition
     * @param runtimeException
     */
    public static void throwIf(boolean condition, RuntimeException runtimeException) {
        if (condition) {
            throw runtimeException;
        }
    }

    /**
     * 条件成立则抛异常
     *
     * @param condition
     * @param errorCode
     */
    public static void throwIf(boolean condition, HttpStatusCode errorCode) {
        throwIf(condition, new BusinessException(errorCode));
    }

    /**
     * 条件成立则抛异常
     *
     * @param condition
     * @param errorCode
     * @param message
     */
    public static void throwIf(boolean condition, HttpStatusCode errorCode, String message) {
        throwIf(condition, new BusinessException(errorCode, message));
    }
}
