package com.campus.market.dao;

import com.campus.market.model.PurchaseWish;
import com.campus.market.model.WearLevel;
import com.campus.market.model.WishState;
import com.campus.market.vo.WishVO;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 求购信息表的数据访问类。
 */
public class WishDao extends BaseDao {

    private static final String VO_SELECT = "SELECT w.id, w.member_id, w.subject_id, w.book_name, w.writer,"
            + " w.press_house, w.course_title, w.expect_price, w.wear_level, w.detail_text, w.contact_info,"
            + " w.campus_area, w.wish_state, w.create_time, s.subject_name,"
            + " m.display_name AS member_name, m.avatar_path AS member_avatar"
            + " FROM purchase_wish w"
            + " LEFT JOIN subject s ON s.id = w.subject_id"
            + " LEFT JOIN member m ON m.id = w.member_id";

    public long insert(PurchaseWish wish) {
        String sql = "INSERT INTO purchase_wish (member_id, subject_id, book_name, writer, press_house,"
                + " course_title, expect_price, wear_level, detail_text, contact_info, campus_area,"
                + " wish_state, create_time, update_time)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return insertAndGetId(sql, wish.getMemberId(), wish.getSubjectId(), wish.getBookName(),
                wish.getWriter(), wish.getPressHouse(), wish.getCourseTitle(), wish.getExpectPrice(),
                wish.getWearLevel(), wish.getDetailText(), wish.getContactInfo(), wish.getCampusArea(),
                wish.getWishState(), wish.getCreateTime(), wish.getUpdateTime());
    }

    public PurchaseWish findById(long id) {
        String sql = "SELECT id, member_id, subject_id, book_name, writer, press_house, course_title,"
                + " expect_price, wear_level, detail_text, contact_info, campus_area, wish_state,"
                + " create_time, update_time FROM purchase_wish WHERE id = ?";
        return queryOne(sql, this::mapWish, id);
    }

    public WishVO findVoById(long id) {
        return queryOne(VO_SELECT + " WHERE w.id = ?", WishDao::mapVo, id);
    }

    public void updateState(long id, int state) {
        update("UPDATE purchase_wish SET wish_state = ?, update_time = CURRENT_TIMESTAMP WHERE id = ?",
                state, id);
    }

    /** 公共求购列表：只显示还在求购中的信息 */
    public List<WishVO> pageOpen(String keyword, int offset, int size) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = VO_SELECT + " WHERE w.wish_state = 0 AND (w.book_name LIKE ? OR w.course_title LIKE ?)"
                + " ORDER BY w.id DESC LIMIT ? OFFSET ?";
        return query(sql, WishDao::mapVo, like, like, size, offset);
    }

    public long countOpen(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT COUNT(*) FROM purchase_wish WHERE wish_state = 0"
                + " AND (book_name LIKE ? OR course_title LIKE ?)";
        return queryCount(sql, like, like);
    }

    public List<WishVO> pageByMember(long memberId, int offset, int size) {
        String sql = VO_SELECT + " WHERE w.member_id = ? ORDER BY w.id DESC LIMIT ? OFFSET ?";
        return query(sql, WishDao::mapVo, memberId, size, offset);
    }

    public long countByMember(long memberId) {
        return queryCount("SELECT COUNT(*) FROM purchase_wish WHERE member_id = ?", memberId);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM purchase_wish");
    }

    private PurchaseWish mapWish(ResultSet rs) throws SQLException {
        PurchaseWish wish = new PurchaseWish();
        wish.setId(rs.getLong("id"));
        wish.setMemberId(rs.getLong("member_id"));
        wish.setSubjectId(rs.getLong("subject_id"));
        wish.setBookName(rs.getString("book_name"));
        wish.setWriter(rs.getString("writer"));
        wish.setPressHouse(rs.getString("press_house"));
        wish.setCourseTitle(rs.getString("course_title"));
        wish.setExpectPrice(rs.getBigDecimal("expect_price"));
        wish.setWearLevel(rs.getInt("wear_level"));
        wish.setDetailText(rs.getString("detail_text"));
        wish.setContactInfo(rs.getString("contact_info"));
        wish.setCampusArea(rs.getString("campus_area"));
        wish.setWishState(rs.getInt("wish_state"));
        wish.setCreateTime(readTime(rs, "create_time"));
        wish.setUpdateTime(readTime(rs, "update_time"));
        return wish;
    }

    private static WishVO mapVo(ResultSet rs) throws SQLException {
        WishVO vo = new WishVO();
        vo.setId(rs.getLong("id"));
        vo.setMemberId(rs.getLong("member_id"));
        vo.setMemberName(rs.getString("member_name"));
        vo.setMemberAvatar(rs.getString("member_avatar"));
        vo.setSubjectId(rs.getLong("subject_id"));
        vo.setSubjectName(rs.getString("subject_name"));
        vo.setBookName(rs.getString("book_name"));
        vo.setWriter(rs.getString("writer"));
        vo.setPressHouse(rs.getString("press_house"));
        vo.setCourseTitle(rs.getString("course_title"));
        vo.setExpectPrice(rs.getBigDecimal("expect_price"));
        vo.setWearLevel(rs.getInt("wear_level"));
        vo.setWearLabel(WearLevel.labelOf(rs.getInt("wear_level")));
        vo.setDetailText(rs.getString("detail_text"));
        vo.setContactInfo(rs.getString("contact_info"));
        vo.setCampusArea(rs.getString("campus_area"));
        vo.setWishState(rs.getInt("wish_state"));
        vo.setWishStateLabel(WishState.labelOf(rs.getInt("wish_state")));
        vo.setCreateTime(readTime(rs, "create_time"));
        return vo;
    }
}
