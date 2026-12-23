package com.campus.market.common;

/**
 * 业务状态码常量。
 * 数字含义参考 HTTP 状态码，前端处理起来比较直观。
 */
public final class ErrorCode {

    public static final int OK = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int CONFLICT = 409;
    public static final int SERVER_ERROR = 500;

    private ErrorCode() {
    }
}
