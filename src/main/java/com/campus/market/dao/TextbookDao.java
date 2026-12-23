package com.campus.market.dao;

import com.campus.market.model.Textbook;
import com.campus.market.model.WearLevel;
import com.campus.market.model.ShelfState;
import com.campus.market.vo.TextbookVO;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 教材表的数据访问类。
 * 列表查询会顺带把学科名、卖家昵称查出来，直接转成 TextbookVO。
 */
public class TextbookDao extends BaseDao {

    private static final String VO_SELECT = "SELECT t.id, t.owner_id, t.subject_id, t.book_name, t.writer,"
            + " t.press_house, t.isbn_code, t.print_edition, t.course_title, t.wear_level, t.list_price,"
            + " t.sale_price, t.inventory, t.cover_path, t.intro_text, t.shelf_state, t.browse_count,"
            + " t.create_time, s.subject_name, m.display_name AS owner_name, m.avatar_path AS owner_avatar"
            + " FROM textbook t"
            + " LEFT JOIN subject s ON s.id = t.subject_id"
            + " LEFT JOIN member m ON m.id = t.owner_id";

    /** 首页/搜索列表：只显示在售且有库存的教材 */
    public List<TextbookVO> pageOnSale(String keyword, Long subjectId, Integer wearLevel,
                                       BigDecimal minPrice, BigDecimal maxPrice, String sort,
                                       int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = marketWhere(keyword, subjectId, wearLevel, minPrice, maxPrice, params);
        String sql = VO_SELECT + where + " ORDER BY " + orderBy(sort) + " LIMIT ? OFFSET ?";
        params.add(size);
        params.add(offset);
        return query(sql, TextbookDao::mapVo, params.toArray());
    }

    public long countOnSale(String keyword, Long subjectId, Integer wearLevel,
                            BigDecimal minPrice, BigDecimal maxPrice) {
        List<Object> params = new ArrayList<>();
        String where = marketWhere(keyword, subjectId, wearLevel, minPrice, maxPrice, params);
        String sql = "SELECT COUNT(*) FROM textbook t" + where;
        Object[] args = params.toArray();
        return queryCount(sql, args);
    }

    /** 我发布的教材 */
    public List<TextbookVO> pageByOwner(long ownerId, int offset, int size) {
        String sql = VO_SELECT + " WHERE t.owner_id = ? ORDER BY t.create_time DESC LIMIT ? OFFSET ?";
        return query(sql, TextbookDao::mapVo, ownerId, size, offset);
    }

    public long countByOwner(long ownerId) {
        return queryCount("SELECT COUNT(*) FROM textbook WHERE owner_id = ?", ownerId);
    }

    /** 后台教材列表，可按上架状态筛选 */
    public List<TextbookVO> pageForAdmin(String keyword, Integer shelfState, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = adminWhere(keyword, shelfState, params);
        String sql = VO_SELECT + where + " ORDER BY t.id DESC LIMIT ? OFFSET ?";
        params.add(size);
        params.add(offset);
        return query(sql, TextbookDao::mapVo, params.toArray());
    }

    public long countForAdmin(String keyword, Integer shelfState) {
        List<Object> params = new ArrayList<>();
        String where = adminWhere(keyword, shelfState, params);
        String sql = "SELECT COUNT(*) FROM textbook t LEFT JOIN member m ON m.id = t.owner_id" + where;
        return queryCount(sql, params.toArray());
    }

    public TextbookVO findVoById(long id) {
        String sql = VO_SELECT + " WHERE t.id = ?";
        return queryOne(sql, TextbookDao::mapVo, id);
    }

    public Textbook findById(long id) {
        String sql = "SELECT id, owner_id, subject_id, book_name, writer, press_house, isbn_code,"
                + " print_edition, course_title, wear_level, list_price, sale_price, inventory, cover_path,"
                + " intro_text, shelf_state, browse_count, create_time, modify_time"
                + " FROM textbook WHERE id = ?";
        return queryOne(sql, this::mapTextbook, id);
    }

    public long insert(Textbook book) {
        String sql = "INSERT INTO textbook (owner_id, subject_id, book_name, writer, press_house, isbn_code,"
                + " print_edition, course_title, wear_level, list_price, sale_price, inventory, cover_path,"
                + " intro_text, shelf_state, browse_count, create_time, modify_time)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)";
        return insertAndGetId(sql, book.getOwnerId(), book.getSubjectId(), book.getBookName(),
                book.getWriter(), book.getPressHouse(), book.getIsbnCode(), book.getPrintEdition(),
                book.getCourseTitle(), book.getWearLevel(), book.getListPrice(), book.getSalePrice(),
                book.getInventory(), book.getCoverPath(), book.getIntroText(), book.getShelfState(),
                book.getCreateTime(), book.getModifyTime());
    }

    public void update(Textbook book) {
        String sql = "UPDATE textbook SET subject_id = ?, book_name = ?, writer = ?, press_house = ?,"
                + " isbn_code = ?, print_edition = ?, course_title = ?, wear_level = ?, list_price = ?,"
                + " sale_price = ?, inventory = ?, cover_path = ?, intro_text = ?, modify_time = ?"
                + " WHERE id = ?";
        update(sql, book.getSubjectId(), book.getBookName(), book.getWriter(), book.getPressHouse(),
                book.getIsbnCode(), book.getPrintEdition(), book.getCourseTitle(), book.getWearLevel(),
                book.getListPrice(), book.getSalePrice(), book.getInventory(), book.getCoverPath(),
                book.getIntroText(), book.getModifyTime(), book.getId());
    }

    public void updateShelfState(long id, int shelfState) {
        update("UPDATE textbook SET shelf_state = ?, modify_time = CURRENT_TIMESTAMP WHERE id = ?",
                shelfState, id);
    }

    public void increaseBrowse(long id) {
        update("UPDATE textbook SET browse_count = browse_count + 1 WHERE id = ?", id);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM textbook");
    }

    public long countByShelfState(int shelfState) {
        return queryCount("SELECT COUNT(*) FROM textbook WHERE shelf_state = ?", shelfState);
    }

    private String marketWhere(String keyword, Long subjectId, Integer wearLevel,
                               BigDecimal minPrice, BigDecimal maxPrice, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE t.shelf_state = 1 AND t.inventory > 0");
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        where.append(" AND (t.book_name LIKE ? OR t.writer LIKE ? OR t.course_title LIKE ?)");
        params.add(like);
        params.add(like);
        params.add(like);
        if (subjectId != null && subjectId > 0) {
            where.append(" AND t.subject_id = ?");
            params.add(subjectId);
        }
        if (wearLevel != null && wearLevel > 0) {
            where.append(" AND t.wear_level = ?");
            params.add(wearLevel);
        }
        if (minPrice != null) {
            where.append(" AND t.sale_price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            where.append(" AND t.sale_price <= ?");
            params.add(maxPrice);
        }
        return where.toString();
    }

    private String adminWhere(String keyword, Integer shelfState, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            where.append(" AND (t.book_name LIKE ? OR t.writer LIKE ? OR m.display_name LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (shelfState != null && shelfState > 0) {
            where.append(" AND t.shelf_state = ?");
            params.add(shelfState);
        }
        return where.toString();
    }

    private String orderBy(String sort) {
        if ("priceAsc".equals(sort)) {
            return "t.sale_price ASC, t.id DESC";
        }
        if ("priceDesc".equals(sort)) {
            return "t.sale_price DESC, t.id DESC";
        }
        if ("hot".equals(sort)) {
            return "t.browse_count DESC, t.id DESC";
        }
        return "t.create_time DESC, t.id DESC";
    }

    /** 把一行结果转成 TextbookVO，收藏列表也会复用这个方法 */
    static TextbookVO mapVo(ResultSet rs) throws SQLException {
        TextbookVO vo = new TextbookVO();
        vo.setId(rs.getLong("id"));
        vo.setOwnerId(rs.getLong("owner_id"));
        vo.setOwnerName(rs.getString("owner_name"));
        vo.setOwnerAvatar(rs.getString("owner_avatar"));
        vo.setSubjectId(rs.getLong("subject_id"));
        vo.setSubjectName(rs.getString("subject_name"));
        vo.setBookName(rs.getString("book_name"));
        vo.setWriter(rs.getString("writer"));
        vo.setPressHouse(rs.getString("press_house"));
        vo.setIsbnCode(rs.getString("isbn_code"));
        vo.setPrintEdition(rs.getString("print_edition"));
        vo.setCourseTitle(rs.getString("course_title"));
        vo.setWearLevel(rs.getInt("wear_level"));
        vo.setWearLabel(WearLevel.labelOf(rs.getInt("wear_level")));
        vo.setListPrice(rs.getBigDecimal("list_price"));
        vo.setSalePrice(rs.getBigDecimal("sale_price"));
        vo.setInventory(rs.getInt("inventory"));
        vo.setCoverPath(rs.getString("cover_path"));
        vo.setIntroText(rs.getString("intro_text"));
        vo.setShelfState(rs.getInt("shelf_state"));
        vo.setShelfLabel(ShelfState.labelOf(rs.getInt("shelf_state")));
        vo.setBrowseCount(rs.getInt("browse_count"));
        vo.setCreateTime(readTime(rs, "create_time"));
        vo.setBookmarked(Boolean.FALSE);
        return vo;
    }

    private Textbook mapTextbook(ResultSet rs) throws SQLException {
        Textbook book = new Textbook();
        book.setId(rs.getLong("id"));
        book.setOwnerId(rs.getLong("owner_id"));
        book.setSubjectId(rs.getLong("subject_id"));
        book.setBookName(rs.getString("book_name"));
        book.setWriter(rs.getString("writer"));
        book.setPressHouse(rs.getString("press_house"));
        book.setIsbnCode(rs.getString("isbn_code"));
        book.setPrintEdition(rs.getString("print_edition"));
        book.setCourseTitle(rs.getString("course_title"));
        book.setWearLevel(rs.getInt("wear_level"));
        book.setListPrice(rs.getBigDecimal("list_price"));
        book.setSalePrice(rs.getBigDecimal("sale_price"));
        book.setInventory(rs.getInt("inventory"));
        book.setCoverPath(rs.getString("cover_path"));
        book.setIntroText(rs.getString("intro_text"));
        book.setShelfState(rs.getInt("shelf_state"));
        book.setBrowseCount(rs.getInt("browse_count"));
        book.setCreateTime(readTime(rs, "create_time"));
        book.setModifyTime(readTime(rs, "modify_time"));
        return book;
    }
}
