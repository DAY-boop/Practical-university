package com.campus.market.resource;

import com.campus.market.common.Result;
import com.campus.market.config.DataSourceManager;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查接口：确认服务与数据库都正常。
 */
@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @GET
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("app", "校园书市");
        data.put("time", LocalDateTime.now().toString());
        try (Connection conn = DataSourceManager.getConnection()) {
            data.put("database", conn.isValid(2) ? "正常" : "异常");
        } catch (Exception e) {
            data.put("database", "连接失败：" + e.getMessage());
        }
        return Result.ok(data);
    }
}
