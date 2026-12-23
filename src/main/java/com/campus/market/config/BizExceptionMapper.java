package com.campus.market.config;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.common.Result;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * 把业务异常转成统一的 JSON，并返回对应的 HTTP 状态码。
 * 例如“请先登录”会返回 401，前端看到 401 就跳转到登录页。
 */
@Provider
public class BizExceptionMapper implements ExceptionMapper<BizException> {

    @Override
    public Response toResponse(BizException exception) {
        int code = exception.getCode();
        int httpStatus;
        if (code == ErrorCode.UNAUTHORIZED) {
            httpStatus = Response.Status.UNAUTHORIZED.getStatusCode();
        } else if (code == ErrorCode.FORBIDDEN) {
            httpStatus = Response.Status.FORBIDDEN.getStatusCode();
        } else if (code == ErrorCode.NOT_FOUND) {
            httpStatus = Response.Status.NOT_FOUND.getStatusCode();
        } else if (code == ErrorCode.CONFLICT) {
            httpStatus = Response.Status.CONFLICT.getStatusCode();
        } else {
            httpStatus = Response.Status.BAD_REQUEST.getStatusCode();
        }
        return Response.status(httpStatus)
                .entity(Result.fail(code, exception.getMessage()))
                .build();
    }
}
