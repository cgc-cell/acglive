package com.acglive.common;

import lombok.Getter;

/**
 * @author cgc
 * @date 2024/11/24
 * @description: 自定义错误码
 */
@Getter
public enum HttpStatusCode {
    SUCCESS(200, "ok"),
    PARAMS_ERROR(400, "请求参数错误"),
    NOT_LOGIN_ERROR(401, "未登录"),
    NO_AUTH_ERROR(403, "无权限"),
    TOO_MANY_REQUEST(429, "请求过于频繁"),
    FORBIDDEN_ERROR(403, "禁止访问"),
    NOT_FOUND_ERROR(404, "请求数据不存在"),
    PARAM_NOT_VALID(422, "参数错误"),
    NULL_ERROR(400, "请求数据为空"),
    SERVICE_UNAVAILABLE(503, "请求服务不可用"),
    SYSTEM_ERROR(500, "系统内部异常"),
    TOKEN_ERROR(400, "Token解析失败"),
    OPERATION_ERROR(500, "操作失败");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 信息
     */
    private final String message;

    HttpStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
