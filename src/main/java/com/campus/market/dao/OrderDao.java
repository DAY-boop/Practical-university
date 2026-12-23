package com.campus.market.dao;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.model.OrderLine;
import com.campus.market.model.OrderState;
import com.campus.market.model.TradeOrder;
import com.campus.market.vo.OrderLineVO;
import com.campus.market.vo.OrderVO;

import java.math.BigDecimal;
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
 * 订单表的数据访问类。
 * 下单和取消订单会同时修改教材库存，所以放在同一个事务里处理。
 */
public class OrderDao extends BaseDao {

    private static final String VO_SELECT = "SELECT o.id, o.trade_no, o.purchaser_id, o.owner_id,"
            + " o.amount_total, o.order_state, o.meet_spot, o.contact_info, o.buyer_note, o.void_reason,"
            + " o.create_time, o.pay_time, o.handover_time, o.finish_time,"
            + " p.display_name AS purchaser_name, s.display_name AS owner_name"
            + " FROM trade_order o"
            + " LEFT JOIN member p ON p.id = o.purchaser_id"
            + " LEFT JOIN member s ON s.id = o.owner_id";

    /**
     * 创建订单（一个事务）：写订单 -> 写明细 -> 扣库存。
     * 库存不足时回滚并抛出业务异常。
     */
    public long createOrder(TradeOrder order, OrderLine line) {
        Connection conn = null;
        try {
            conn = openConnection();
            conn.setAutoCommit(false);

            long orderId = insertOrder(conn, order);
            insertLine(conn, orderId, line);

            String reduceSql = "UPDATE textbook SET inventory = inventory - ? WHERE id = ? AND inventory >= ?";
            try (PreparedStatement ps = conn.prepareStatement(reduceSql)) {
                ps.setInt(1, line.getQuantity());
                ps.setLong(2, line.getTextbookId());
                ps.setInt(3, line.getQuantity());
                if (ps.executeUpdate() == 0) {
                    throw new BizException(ErrorCode.CONFLICT, "该教材库存不足，可能刚被别人买走了");
                }
            }
            updateSoldOut(conn, line.getTextbookId());

            conn.commit();
            return orderId;
        } catch (BizException e) {
            rollback(conn);
            throw e;
        } catch (SQLException e) {
            rollback(conn);
            throw new IllegalStateException("创建订单失败", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public TradeOrder findById(long id) {
        String sql = "SELECT id, trade_no, purchaser_id, owner_id, amount_total, order_state, meet_spot,"
                + " contact_info, buyer_note, void_reason, create_time, pay_time, handover_time, finish_time"
                + " FROM trade_order WHERE id = ?";
        return queryOne(sql, this::mapOrder, id);
    }

    /** 查询订单详情，带上明细 */
    public OrderVO findVoById(long id) {
        String sql = VO_SELECT + " WHERE o.id = ?";
        OrderVO vo = queryOne(sql, OrderDao::mapVo, id);
        if (vo != null) {
            vo.setLines(findLines(id));
        }
        return vo;
    }

    public List<OrderVO> pageByPurchaser(long purchaserId, int offset, int size) {
        String sql = VO_SELECT + " WHERE o.purchaser_id = ? ORDER BY o.id DESC LIMIT ? OFFSET ?";
        return query(sql, OrderDao::mapVo, purchaserId, size, offset);
    }

    public long countByPurchaser(long purchaserId) {
        return queryCount("SELECT COUNT(*) FROM trade_order WHERE purchaser_id = ?", purchaserId);
    }

    public List<OrderVO> pageByOwner(long ownerId, int offset, int size) {
        String sql = VO_SELECT + " WHERE o.owner_id = ? ORDER BY o.id DESC LIMIT ? OFFSET ?";
        return query(sql, OrderDao::mapVo, ownerId, size, offset);
    }

    public long countByOwner(long ownerId) {
        return queryCount("SELECT COUNT(*) FROM trade_order WHERE owner_id = ?", ownerId);
    }

    /** 后台订单列表 */
    public List<OrderVO> pageForAdmin(String keyword, Integer orderState, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String sql = VO_SELECT + adminWhere(keyword, orderState, params) + " ORDER BY o.id DESC LIMIT ? OFFSET ?";
        params.add(size);
        params.add(offset);
        return query(sql, OrderDao::mapVo, params.toArray());
    }

    public long countForAdmin(String keyword, Integer orderState) {
        List<Object> params = new ArrayList<>();
        String where = adminWhere(keyword, orderState, params);
        String sql = "SELECT COUNT(*) FROM trade_order o"
                + " LEFT JOIN member p ON p.id = o.purchaser_id"
                + " LEFT JOIN member s ON s.id = o.owner_id" + where;
        return queryCount(sql, params.toArray());
    }

    /** 付款：待付款 -> 待交付 */
    public int markPaid(long id, LocalDateTime time) {
        String sql = "UPDATE trade_order SET order_state = ?, pay_time = ? WHERE id = ? AND order_state = ?";
        return update(sql, OrderState.TO_HANDOVER.getCode(), time, id, OrderState.UNPAID.getCode());
    }

    /** 卖家交付：待交付 -> 待确认 */
    public int markHandover(long id, LocalDateTime time) {
        String sql = "UPDATE trade_order SET order_state = ?, handover_time = ? WHERE id = ? AND order_state = ?";
        return update(sql, OrderState.TO_CONFIRM.getCode(), time, id, OrderState.TO_HANDOVER.getCode());
    }

    /** 买家确认收货：待确认 -> 已完成 */
    public int markFinished(long id, LocalDateTime time) {
        String sql = "UPDATE trade_order SET order_state = ?, finish_time = ? WHERE id = ? AND order_state = ?";
        return update(sql, OrderState.FINISHED.getCode(), time, id, OrderState.TO_CONFIRM.getCode());
    }

    /**
     * 取消订单（一个事务）：改订单状态 -> 把库存加回去。
     * 已经完成或已经取消的订单不能取消。
     */
    public boolean cancelOrder(long orderId, String reason, LocalDateTime time) {
        Connection conn = null;
        try {
            conn = openConnection();
            conn.setAutoCommit(false);

            String sql = "UPDATE trade_order SET order_state = ?, void_reason = ?, finish_time = ?"
                    + " WHERE id = ? AND order_state IN (?, ?)";
            int rows;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, OrderState.CANCELED.getCode());
                ps.setString(2, reason);
                ps.setTimestamp(3, Timestamp.valueOf(time));
                ps.setLong(4, orderId);
                ps.setInt(5, OrderState.UNPAID.getCode());
                ps.setInt(6, OrderState.TO_HANDOVER.getCode());
                rows = ps.executeUpdate();
            }
            if (rows == 0) {
                conn.rollback();
                return false;
            }

            List<OrderLine> lines = readLines(conn, orderId);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE textbook SET inventory = inventory + ? WHERE id = ?")) {
                for (OrderLine line : lines) {
                    ps.setInt(1, line.getQuantity());
                    ps.setLong(2, line.getTextbookId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE textbook SET shelf_state = 1 WHERE id = ? AND shelf_state = 3 AND inventory > 0")) {
                for (OrderLine line : lines) {
                    ps.setLong(1, line.getTextbookId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollback(conn);
            throw new IllegalStateException("取消订单失败", e);
        } finally {
            closeQuietly(conn);
        }
    }

    /** 找出超时未付款的订单 id，供定时任务关闭 */
    public List<Long> findTimeoutOrderIds(LocalDateTime before) {
        String sql = "SELECT id FROM trade_order WHERE order_state = ? AND create_time < ?";
        return query(sql, rs -> rs.getLong(1), OrderState.UNPAID.getCode(), before);
    }

    public List<OrderLineVO> findLines(long orderId) {
        String sql = "SELECT textbook_id, book_name_snap, cover_snap, price_snap, quantity, line_total"
                + " FROM order_line WHERE order_id = ? ORDER BY id ASC";
        return query(sql, rs -> {
            OrderLineVO line = new OrderLineVO();
            line.setTextbookId(rs.getLong("textbook_id"));
            line.setBookName(rs.getString("book_name_snap"));
            line.setCoverSnap(rs.getString("cover_snap"));
            line.setPrice(rs.getBigDecimal("price_snap"));
            line.setQuantity(rs.getInt("quantity"));
            line.setLineTotal(rs.getBigDecimal("line_total"));
            return line;
        }, orderId);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM trade_order");
    }

    public long countByState(int state) {
        return queryCount("SELECT COUNT(*) FROM trade_order WHERE order_state = ?", state);
    }

    public long countToday() {
        String sql = "SELECT COUNT(*) FROM trade_order WHERE create_time >= ?";
        return queryCount(sql, LocalDateTime.now().toLocalDate().atStartOfDay());
    }

    /** 已完成订单的成交总额 */
    public BigDecimal sumFinishedAmount() {
        String sql = "SELECT COALESCE(SUM(amount_total), 0) FROM trade_order WHERE order_state = ?";
        BigDecimal value = queryOne(sql, rs -> rs.getBigDecimal(1), OrderState.FINISHED.getCode());
        return value == null ? BigDecimal.ZERO : value;
    }

    private long insertOrder(Connection conn, TradeOrder order) throws SQLException {
        String sql = "INSERT INTO trade_order (trade_no, purchaser_id, owner_id, amount_total, order_state,"
                + " meet_spot, contact_info, buyer_note, create_time)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getTradeNo());
            ps.setLong(2, order.getPurchaserId());
            ps.setLong(3, order.getOwnerId());
            ps.setBigDecimal(4, order.getAmountTotal());
            ps.setInt(5, order.getOrderState());
            ps.setString(6, order.getMeetSpot());
            ps.setString(7, order.getContactInfo());
            ps.setString(8, order.getBuyerNote());
            ps.setTimestamp(9, Timestamp.valueOf(order.getCreateTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private void insertLine(Connection conn, long orderId, OrderLine line) throws SQLException {
        String sql = "INSERT INTO order_line (order_id, textbook_id, book_name_snap, cover_snap, price_snap,"
                + " quantity, line_total) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, line.getTextbookId());
            ps.setString(3, line.getBookNameSnap());
            ps.setString(4, line.getCoverSnap());
            ps.setBigDecimal(5, line.getPriceSnap());
            ps.setInt(6, line.getQuantity());
            ps.setBigDecimal(7, line.getLineTotal());
            ps.executeUpdate();
        }
    }

    private void updateSoldOut(Connection conn, long textbookId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE textbook SET shelf_state = 3 WHERE id = ? AND inventory <= 0")) {
            ps.setLong(1, textbookId);
            ps.executeUpdate();
        }
    }

    private List<OrderLine> readLines(Connection conn, long orderId) throws SQLException {
        List<OrderLine> lines = new ArrayList<>();
        String sql = "SELECT textbook_id, quantity FROM order_line WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderLine line = new OrderLine();
                    line.setTextbookId(rs.getLong("textbook_id"));
                    line.setQuantity(rs.getInt("quantity"));
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    private String adminWhere(String keyword, Integer orderState, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            where.append(" AND (o.trade_no LIKE ? OR p.display_name LIKE ? OR s.display_name LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (orderState != null && orderState >= 0) {
            where.append(" AND o.order_state = ?");
            params.add(orderState);
        }
        return where.toString();
    }

    private TradeOrder mapOrder(ResultSet rs) throws SQLException {
        TradeOrder order = new TradeOrder();
        order.setId(rs.getLong("id"));
        order.setTradeNo(rs.getString("trade_no"));
        order.setPurchaserId(rs.getLong("purchaser_id"));
        order.setOwnerId(rs.getLong("owner_id"));
        order.setAmountTotal(rs.getBigDecimal("amount_total"));
        order.setOrderState(rs.getInt("order_state"));
        order.setMeetSpot(rs.getString("meet_spot"));
        order.setContactInfo(rs.getString("contact_info"));
        order.setBuyerNote(rs.getString("buyer_note"));
        order.setVoidReason(rs.getString("void_reason"));
        order.setCreateTime(readTime(rs, "create_time"));
        order.setPayTime(readTime(rs, "pay_time"));
        order.setHandoverTime(readTime(rs, "handover_time"));
        order.setFinishTime(readTime(rs, "finish_time"));
        return order;
    }

    static OrderVO mapVo(ResultSet rs) throws SQLException {
        OrderVO vo = new OrderVO();
        vo.setId(rs.getLong("id"));
        vo.setTradeNo(rs.getString("trade_no"));
        vo.setPurchaserId(rs.getLong("purchaser_id"));
        vo.setPurchaserName(rs.getString("purchaser_name"));
        vo.setOwnerId(rs.getLong("owner_id"));
        vo.setOwnerName(rs.getString("owner_name"));
        vo.setAmountTotal(rs.getBigDecimal("amount_total"));
        vo.setOrderState(rs.getInt("order_state"));
        vo.setOrderStateLabel(OrderState.labelOf(rs.getInt("order_state")));
        vo.setMeetSpot(rs.getString("meet_spot"));
        vo.setContactInfo(rs.getString("contact_info"));
        vo.setBuyerNote(rs.getString("buyer_note"));
        vo.setVoidReason(rs.getString("void_reason"));
        vo.setCreateTime(readTime(rs, "create_time"));
        vo.setPayTime(readTime(rs, "pay_time"));
        vo.setHandoverTime(readTime(rs, "handover_time"));
        vo.setFinishTime(readTime(rs, "finish_time"));
        vo.setReviewed(Boolean.FALSE);
        return vo;
    }

    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // 回滚失败时不做特殊处理，保留原始异常抛出
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
                // 关闭失败不影响业务
            }
        }
    }
}
