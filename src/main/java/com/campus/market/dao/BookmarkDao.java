package com.campus.market.dao;

import com.campus.market.vo.TextbookVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 收藏表的数据访问类。
 */
public class BookmarkDao extends BaseDao {

    public boolean exists(long memberId, long textbookId) {
        String sql = "SELECT COUNT(*) FROM bookmark WHERE member_id = ? AND textbook_id = ?";
        return queryCount(sql, memberId, textbookId) > 0;
    }

    public void add(long memberId, long textbookId) {
        String sql = "INSERT INTO bookmark (member_id, textbook_id, create_time) VALUES (?, ?, ?)";
        update(sql, memberId, textbookId, LocalDateTime.now());
    }

    public void remove(long memberId, long textbookId) {
        update("DELETE FROM bookmark WHERE member_id = ? AND textbook_id = ?", memberId, textbookId);
    }

    public List<TextbookVO> listBooks(long memberId) {
        String sql = "SELECT t.id, t.owner_id, t.subject_id, t.book_name, t.writer, t.press_house,"
                + " t.isbn_code, t.print_edition, t.course_title, t.wear_level, t.list_price, t.sale_price,"
                + " t.inventory, t.cover_path, t.intro_text, t.shelf_state, t.browse_count, t.create_time,"
                + " s.subject_name, m.display_name AS owner_name, m.avatar_path AS owner_avatar"
                + " FROM bookmark b"
                + " JOIN textbook t ON t.id = b.textbook_id"
                + " LEFT JOIN subject s ON s.id = t.subject_id"
                + " LEFT JOIN member m ON m.id = t.owner_id"
                + " WHERE b.member_id = ? ORDER BY b.create_time DESC";
        return query(sql, TextbookDao::mapVo, memberId);
    }
}
