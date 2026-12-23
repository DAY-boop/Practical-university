package com.campus.market.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 建表脚本执行器：读取 resources/db/schema.sql，按分号切成一条条 SQL 依次执行。
 */
public final class SchemaExecutor {

    private SchemaExecutor() {
    }

    public static void execute(String resourcePath) {
        String script = readScript(resourcePath);
        List<String> statements = splitStatements(script);
        try (Connection conn = DataSourceManager.getConnection();
             Statement statement = conn.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (Exception e) {
            throw new IllegalStateException("执行建表脚本失败：" + e.getMessage(), e);
        }
    }

    private static String readScript(String resourcePath) {
        try (InputStream input = SchemaExecutor.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("找不到脚本文件：" + resourcePath);
            }
            StringBuilder text = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // 去掉整行的注释，简化后续拆分
                    String trimmed = line.trim();
                    if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                        continue;
                    }
                    text.append(line).append('\n');
                }
            }
            return text.toString();
        } catch (Exception e) {
            throw new IllegalStateException("读取建表脚本失败", e);
        }
    }

    private static List<String> splitStatements(String script) {
        List<String> list = new ArrayList<>();
        for (String part : script.split(";")) {
            String sql = part.trim();
            if (!sql.isEmpty()) {
                list.add(sql);
            }
        }
        return list;
    }
}
