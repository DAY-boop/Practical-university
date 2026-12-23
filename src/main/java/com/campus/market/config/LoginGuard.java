package com.campus.market.config;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.model.Member;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;

/**
 * 登录拦截器。
 * 在接口执行前检查 Session 中是否有登录会员，
 * 只有少数浏览类接口（首页列表、教材详情、求购列表等）允许游客访问。
 */
@Provider
@PreMatching
public class LoginGuard implements ContainerRequestFilter {

    @Context
    private HttpServletRequest request;

    @Override
    public void filter(ContainerRequestContext context) {
        String method = context.getMethod();
        String path = pathOf(request);

        // 浏览器跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return;
        }
        if (isOpen(method, path)) {
            return;
        }

        Member member = CurrentUser.find(request);
        if (member == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "请先登录后再操作");
        }
        if (member.getAccountState() != null && member.getAccountState() == 0) {
            throw new BizException(ErrorCode.FORBIDDEN, "该账号已被封禁，请联系管理员");
        }
    }

    /** 计算不带上下文路径的请求路径，例如 /api/textbooks/3 */
    private String pathOf(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        return uri;
    }

    /**
     * 游客可以访问的接口：
     * 健康检查、注册登录、学科列表、在售教材列表与详情、评价列表、求购列表、图片读取
     */
    private boolean isOpen(String method, String path) {
        if ("/api/health".equals(path)) {
            return true;
        }
        if (path.startsWith("/api/session/register")
                || path.startsWith("/api/session/login")
                || path.startsWith("/api/session/current")) {
            return true;
        }
        if (!"GET".equalsIgnoreCase(method)) {
            return false;
        }
        if ("/api/subjects".equals(path)) {
            return true;
        }
        if ("/api/textbooks".equals(path) || path.matches("/api/textbooks/\\d+")) {
            return true;
        }
        if ("/api/reviews".equals(path)) {
            return true;
        }
        if ("/api/wishes".equals(path) || path.matches("/api/wishes/\\d+")) {
            return true;
        }
        return path.startsWith("/api/uploads/");
    }
}
