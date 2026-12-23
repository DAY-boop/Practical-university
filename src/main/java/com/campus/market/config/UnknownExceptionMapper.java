package com.campus.market.config;

import com.campus.market.common.ErrorCode;
import com.campus.market.common.Result;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 兜底异常处理：没被业务异常捕获的错误统一返回 500，避免把堆栈信息暴露给页面。
 */
@Provider
public class UnknownExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(UnknownExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        LOG.log(Level.SEVERE, "接口执行出错", exception);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Result.fail(ErrorCode.SERVER_ERROR, "服务器内部错误，请稍后再试"))
                .build();
    }
}
