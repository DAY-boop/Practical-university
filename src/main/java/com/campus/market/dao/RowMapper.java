package com.campus.market.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 把 ResultSet 的一行转成 Java 对象。
 * 每个 Dao 里需要转换时传一个 lambda，例如 rs -> { ... }。
 */
@FunctionalInterface
public interface RowMapper<T> {

    T map(ResultSet rs) throws SQLException;
}
