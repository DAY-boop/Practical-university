package com.campus.market.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接池管理。
 * 项目启动时读取 classpath 下的 db.properties，创建 HikariCP 连接池；
 * 其它地方想拿连接，只需要调用 DataSourceManager.getConnection()。
 */
public final class DataSourceManager {

    private static final Properties CONFIG = new Properties();
    private static HikariDataSource dataSource;

    private DataSourceManager() {
    }

    /** 读取配置并创建连接池（只在项目启动时调用一次） */
    public static synchronized void init() {
        if (dataSource != null) {
            return;
        }
        loadProperties();
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(property("db.driver", "org.h2.Driver"));
        config.setJdbcUrl(property("db.url", "jdbc:h2:mem:campus_market;MODE=MySQL;DB_CLOSE_DELAY=-1"));
        config.setUsername(property("db.username", "sa"));
        config.setPassword(property("db.password", ""));
        config.setMaximumPoolSize(Integer.parseInt(property("db.poolSize", "10")));
        config.setPoolName("campus-pool");
        dataSource = new HikariDataSource(config);
    }

    /** 获取数据库连接 */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            init();
        }
        return dataSource.getConnection();
    }

    /** 读取一项配置，优先取 JVM 参数，其次取 db.properties */
    public static String property(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = CONFIG.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    /** 关闭连接池 */
    public static synchronized void shutdown() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }

    private static void loadProperties() {
        if (!CONFIG.isEmpty()) {
            return;
        }
        try (InputStream input = DataSourceManager.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                CONFIG.load(input);
            }
        } catch (Exception e) {
            throw new IllegalStateException("读取 db.properties 失败", e);
        }
    }
}
