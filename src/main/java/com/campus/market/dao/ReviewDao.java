package com.campus.market.dao;

import com.campus.market.model.BookReview;
import com.campus.market.vo.ReviewVO;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 教材评价表的数据访问类。
 */
public class ReviewDao extends BaseDao {

    private static final String VO_SELECT = "SELECT r.id, r.order_id, r.textbook_id, r.writer_id, r.target_id,"
            + " r.star_level, r.review_text, r.create_time,"
            + " w.display_name AS writer_name, w.avatar_path AS writer_avatar,"
            + " t.display_name AS target_name, b.book_name AS book_name"
            + " FROM book_review r"
            + " LEFT JOIN member w ON w.id = r.writer_id"
            + " LEFT JOIN member t ON t.id = r.target_id"
            + " LEFT JOIN textbook b ON b.id = r.textbook_id";

    public long insert(BookReview review) {
        String sql = "INSERT INTO book_review (order_id, textbook_id, writer_id, target_id, star_level,"
                + " review_text, create_time) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return insertAndGetId(sql, review.getOrderId(), review.getTextbookId(), review.getWriterId(),
                review.getTargetId(), review.getStarLevel(), review.getReviewText(), review.getCreateTime());
    }

    public boolean existsByOrderAndWriter(long orderId, long writerId) {
        String sql = "SELECT COUNT(*) FROM book_review WHERE order_id = ? AND writer_id = ?";
        return queryCount(sql, orderId, writerId) > 0;
    }

    public List<ReviewVO> listByTextbook(long textbookId) {
        String sql = VO_SELECT + " WHERE r.textbook_id = ? ORDER BY r.id DESC";
        return query(sql, ReviewDao::mapVo, textbookId);
    }

    public List<ReviewVO> listByWriter(long writerId) {
        String sql = VO_SELECT + " WHERE r.writer_id = ? ORDER BY r.id DESC";
        return query(sql, ReviewDao::mapVo, writerId);
    }

    public long countByTextbook(long textbookId) {
        return queryCount("SELECT COUNT(*) FROM book_review WHERE textbook_id = ?", textbookId);
    }

    public double avgStarByTextbook(long textbookId) {
        String sql = "SELECT COALESCE(AVG(star_level), 0) FROM book_review WHERE textbook_id = ?";
        Double value = queryOne(sql, rs -> rs.getDouble(1), textbookId);
        return value == null ? 0D : value;
    }

    private static ReviewVO mapVo(ResultSet rs) throws SQLException {
        ReviewVO vo = new ReviewVO();
        vo.setId(rs.getLong("id"));
        vo.setOrderId(rs.getLong("order_id"));
        vo.setTextbookId(rs.getLong("textbook_id"));
        vo.setBookName(rs.getString("book_name"));
        vo.setWriterId(rs.getLong("writer_id"));
        vo.setWriterName(rs.getString("writer_name"));
        vo.setWriterAvatar(rs.getString("writer_avatar"));
        vo.setTargetId(rs.getLong("target_id"));
        vo.setTargetName(rs.getString("target_name"));
        vo.setStarLevel(rs.getInt("star_level"));
        vo.setReviewText(rs.getString("review_text"));
        vo.setCreateTime(readTime(rs, "create_time"));
        return vo;
    }
}
