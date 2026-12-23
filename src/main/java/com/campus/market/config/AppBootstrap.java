package com.campus.market.config;

import com.campus.market.scheduler.TradeExpiryTask;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * 项目启动监听器。
 * 负责：创建连接池 -> 自动建表 -> 写入演示数据 -> 启动超时关单线程。
 */
public class AppBootstrap implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        System.out.println("[校园书市] 正在初始化数据库连接池...");
        DataSourceManager.init();

        if ("true".equalsIgnoreCase(DataSourceManager.property("db.autoInit", "true"))) {
            SchemaExecutor.execute("db/schema.sql");
            SeedData.run();
        }

        TradeExpiryTask.start();
        System.out.println("[校园书市] 初始化完成");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        TradeExpiryTask.stop();
        DataSourceManager.shutdown();
    }
}
