package com.campus.market.config;

import com.campus.market.common.PasswordTool;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;

/**
 * 演示数据初始化。
 * 第一次启动时写入学科、超级管理员、演示学生和几本教材；
 * 已经存在数据时直接跳过，所以重启不会重复插入。
 */
public final class SeedData {

    private SeedData() {
    }

    public static void run() {
        try (Connection conn = DataSourceManager.getConnection()) {
            if (countMembers(conn) > 0) {
                return;
            }
            insertSubjects(conn);
            long adminId = insertMember(conn, "admin", "root123", "超级管理员", 2);
            long teacherId = insertMember(conn, "teacher", "123456", "书市管理员", 1);
            long studentId = insertMember(conn, "student", "123456", "林小满", 0);
            insertTextbooks(conn, studentId);
            System.out.println("[校园书市] 演示数据已写入：admin/root123, teacher/123456, student/123456");
            System.out.println("[校园书市] 超级管理员 id=" + adminId + "，管理员 id=" + teacherId);
        } catch (Exception e) {
            throw new IllegalStateException("初始化演示数据失败：" + e.getMessage(), e);
        }
    }

    private static long countMembers(Connection conn) throws Exception {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM member")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private static void insertSubjects(Connection conn) throws Exception {
        String[] names = {"计算机", "数学", "外语", "经济管理", "文学", "物理", "化学", "法学"};
        String sql = "INSERT INTO subject (subject_name, up_id, seq_no) VALUES (?, 0, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int seq = 1;
            for (String name : names) {
                ps.setString(1, name);
                ps.setInt(2, seq++);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static long insertMember(Connection conn, String loginName, String rawPassword,
                                     String displayName, int role) throws Exception {
        String salt = PasswordTool.newSalt();
        String hash = PasswordTool.digest(rawPassword, salt);
        String sql = "INSERT INTO member (login_name, secret_hash, secret_salt, display_name, mobile,"
                + " campus_area, member_role, credit_points, account_state, join_time, update_time)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime now = LocalDateTime.now();
            ps.setString(1, loginName);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, displayName);
            ps.setString(5, "13800000000");
            ps.setString(6, "东校区");
            ps.setInt(7, role);
            ps.setInt(8, 100);
            ps.setObject(9, now);
            ps.setObject(10, now);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private static void insertTextbooks(Connection conn, long ownerId) throws Exception {
        String sql = "INSERT INTO textbook (owner_id, subject_id, book_name, writer, press_house, isbn_code,"
                + " print_edition, course_title, wear_level, list_price, sale_price, inventory, intro_text,"
                + " shelf_state, browse_count, create_time, modify_time)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, 1, 0, ?, ?)";
        Object[][] rows = {
                {1L, "Java 核心技术 卷I", "凯 S.霍斯特曼", "机械工业出版社", "9787111636663", "第12版",
                        "面向对象程序设计", 2, new BigDecimal("149.00"), new BigDecimal("58.00"),
                        "只在第三章写过少量铅笔笔记，其余页面干净，附赠课堂笔记复印件。"},
                {2L, "高等数学 上册", "同济大学数学系", "高等教育出版社", "9787040396638", "第七版",
                        "高等数学A", 3, new BigDecimal("45.80"), new BigDecimal("16.00"),
                        "期末复习用书，书角有轻微卷边，内页完整无缺页。"},
                {3L, "新编大学英语 综合教程2", "应惠兰", "外语教学与研究出版社", "9787513557283", "第三版",
                        "大学英语", 2, new BigDecimal("52.90"), new BigDecimal("19.90"),
                        "听力光盘还在，课后习题答案写在便签纸上随书一起给。"},
                {4L, "管理学原理", "周三多", "高等教育出版社", "9787040458329", "第五版",
                        "管理学", 4, new BigDecimal("49.50"), new BigDecimal("12.00"),
                        "重点章节用荧光笔标注过，适合直接拿来复习。"},
                {5L, "中国现代文学三十年", "钱理群", "北京大学出版社", "9787301286036", "修订版",
                        "中国现代文学史", 1, new BigDecimal("68.00"), new BigDecimal("32.00"),
                        "几乎全新，只翻过前两章，无笔记无划线。"},
                {6L, "大学物理 上册", "马文蔚", "高等教育出版社", "9787040502787", "第六版",
                        "大学物理", 3, new BigDecimal("43.60"), new BigDecimal("15.50"),
                        "书本保存良好，随书附赠实验报告模板。"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : rows) {
                LocalDateTime now = LocalDateTime.now();
                ps.setLong(1, ownerId);
                ps.setLong(2, (Long) row[0]);
                ps.setString(3, (String) row[1]);
                ps.setString(4, (String) row[2]);
                ps.setString(5, (String) row[3]);
                ps.setString(6, (String) row[4]);
                ps.setString(7, (String) row[5]);
                ps.setString(8, (String) row[6]);
                ps.setInt(9, (Integer) row[7]);
                ps.setBigDecimal(10, (BigDecimal) row[8]);
                ps.setBigDecimal(11, (BigDecimal) row[9]);
                ps.setString(12, (String) row[10]);
                ps.setObject(13, now);
                ps.setObject(14, now);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
