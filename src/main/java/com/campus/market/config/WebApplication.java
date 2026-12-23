package com.campus.market.config;

import jakarta.ws.rs.core.Application;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import com.campus.market.resource.AdminResource;
import com.campus.market.resource.BookmarkResource;
import com.campus.market.resource.HealthResource;
import com.campus.market.resource.ReviewResource;
import com.campus.market.resource.SessionResource;
import com.campus.market.resource.SubjectResource;
import com.campus.market.resource.TextbookResource;
import com.campus.market.resource.TradeResource;
import com.campus.market.resource.UploadResource;
import com.campus.market.resource.WishResource;

/**
 * JAX-RS 应用入口。
 * 这里把接口类、过滤器、异常处理器一个个注册进去，
 * 和 web.xml 中的 jakarta.ws.rs.Application 参数对应。
 */
public class WebApplication extends ResourceConfig {

    public WebApplication() {
        // 接口
        register(HealthResource.class);
        register(SessionResource.class);
        register(SubjectResource.class);
        register(TextbookResource.class);
        register(BookmarkResource.class);
        register(TradeResource.class);
        register(ReviewResource.class);
        register(WishResource.class);
        register(AdminResource.class);
        register(UploadResource.class);

        // JSON 支持
        register(JacksonFeature.class);
        register(JacksonConfig.class);

        // 过滤器与异常处理
        register(LoginGuard.class);
        register(CorsFilter.class);
        register(BizExceptionMapper.class);
        register(UnknownExceptionMapper.class);
    }
}
