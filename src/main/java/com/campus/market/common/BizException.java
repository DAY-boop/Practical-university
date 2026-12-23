package com.campus.market.common;

/**
 * 业务异常。
 * Service 层遇到不合法的请求时直接抛出，由 BizExceptionMapper 转成 JSON 返回。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(ErrorCode.BAD_REQUEST, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
