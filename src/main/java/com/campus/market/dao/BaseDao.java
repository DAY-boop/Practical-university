package com.campus.market.dao;

import com.campus.market.config.DataSourceManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dao 基类：把“拿连接、设置参数、关闭资源”这些重复代码集中在这里。
 * 子类只需要写自己的 SQL 和结果集转换。
 */
public abstract class BaseDao {

    protected Connection openConnection() throws SQLException {
        return DataSourceManager.getConnection();
    }

    /** 执行 INSERT / UPDATE / DELETE，返回受影响行数 */
    protected int update(String sql, Object... params) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("执行 SQL 失败：" + sql, e);
        }
    }

    /** 执行 INSERT 并返回自增主键 */
    protected long insertAndGetId(String sql, Object... params) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return 0L;
        } catch (SQLException e) {
            throw new IllegalStateException("执行插入失败：" + sql, e);
        }
    }

    /** 查询单个对象，没有结果时返回 null */
    protected <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 查询列表 */
    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("查询失败：" + sql, e);
        }
    }

    /** 查询单个数字，例如 COUNT(*) */
    protected long queryCount(String sql, Object... params) {
        Long value = queryOne(sql, rs -> rs.getLong(1), params);
        return value == null ? 0L : value;
    }

    private void fill(PreparedStatement ps, Object[] params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            if (value instanceof LocalDateTime) {
                ps.setTimestamp(i + 1, Timestamp.valueOf((LocalDateTime) value));
            } else {
                ps.setObject(i + 1, value);
            }
        }
    }

    /** 读取可能为空的 DATETIME 列 */
    protected static LocalDateTime readTime(ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
