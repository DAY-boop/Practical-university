package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.common.PageData;
import com.campus.market.dao.MemberDao;
import com.campus.market.dao.OrderDao;
import com.campus.market.dao.ReviewDao;
import com.campus.market.dao.TextbookDao;
import com.campus.market.dto.OrderForm;
import com.campus.market.model.Member;
import com.campus.market.model.OrderLine;
import com.campus.market.model.OrderState;
import com.campus.market.model.ShelfState;
import com.campus.market.model.Textbook;
import com.campus.market.model.TradeOrder;
import com.campus.market.util.TradeNoBuilder;
import com.campus.market.vo.OrderVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单相关的业务逻辑。
 * 流程：待付款 -> 待交付 -> 待确认 -> 已完成，未完成前双方都可以取消。
 */
public class OrderService {

    private final OrderDao orderDao = new OrderDao();
    private final TextbookDao textbookDao = new TextbookDao();
    private final ReviewDao reviewDao = new ReviewDao();
    private final MemberDao memberDao = new MemberDao();

    /** 下单 */
    public OrderVO create(Member buyer, OrderForm form) {
        if (form.getTextbookId() == null) {
            throw new BizException("请选择要购买的教材");
        }
        Textbook book = textbookDao.findById(form.getTextbookId());
        if (book == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "教材不存在");
        }
        if (book.getOwnerId().equals(buyer.getId())) {
            throw new BizException("不能购买自己发布的教材");
        }
        if (book.getShelfState() != ShelfState.ON_SALE.getCode()) {
            throw new BizException("该教材当前不可购买");
        }
        int quantity = form.getQuantity() == null ? 1 : form.getQuantity();
        if (quantity < 1) {
            throw new BizException("购买数量至少为 1");
        }
        if (book.getInventory() == null || book.getInventory() < quantity) {
            throw new BizException(ErrorCode.CONFLICT, "库存不足，最多可购买 " + book.getInventory() + " 本");
        }
        String contact = form.getContactInfo() == null ? "" : form.getContactInfo().trim();
        if (contact.isEmpty()) {
            throw new BizException("请填写联系方式，方便卖家联系你");
        }

        BigDecimal amount = book.getSalePrice().multiply(new BigDecimal(quantity));

        TradeOrder order = new TradeOrder();
        order.setTradeNo(TradeNoBuilder.next());
        order.setPurchaserId(buyer.getId());
        order.setOwnerId(book.getOwnerId());
        order.setAmountTotal(amount);
        order.setOrderState(OrderState.UNPAID.getCode());
        order.setMeetSpot(trim(form.getMeetSpot()));
        order.setContactInfo(contact);
        order.setBuyerNote(trim(form.getBuyerNote()));
        order.setCreateTime(LocalDateTime.now());

        OrderLine line = new OrderLine();
        line.setTextbookId(book.getId());
        line.setBookNameSnap(book.getBookName());
        line.setCoverSnap(book.getCoverPath());
        line.setPriceSnap(book.getSalePrice());
        line.setQuantity(quantity);
        line.setLineTotal(amount);

        long orderId = orderDao.createOrder(order, line);
        return orderDao.findVoById(orderId);
    }

    /** 我的订单：role=buyer 我买到的，role=seller 我卖出的 */
    public PageData<OrderVO> list(Member current, String role, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;

        boolean seller = "seller".equalsIgnoreCase(role);
        long total = seller ? orderDao.countByOwner(current.getId())
                : orderDao.countByPurchaser(current.getId());
        List<OrderVO> records = seller ? orderDao.pageByOwner(current.getId(), offset, pageSize)
                : orderDao.pageByPurchaser(current.getId(), offset, pageSize);
        for (OrderVO vo : records) {
            vo.setLines(orderDao.findLines(vo.getId()));
            vo.setReviewed(reviewDao.existsByOrderAndWriter(vo.getId(), current.getId()));
        }
        return PageData.of(pageNo, pageSize, total, records);
    }

    /** 订单详情，只有买卖双方和管理员可以看 */
    public OrderVO detail(Member current, long id) {
        OrderVO vo = orderDao.findVoById(id);
        if (vo == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        boolean related = vo.getPurchaserId().equals(current.getId())
                || vo.getOwnerId().equals(current.getId());
        if (!related && !current.isManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权查看该订单");
        }
        vo.setReviewed(reviewDao.existsByOrderAndWriter(id, current.getId()));
        return vo;
    }

    /** 买家付款 */
    public void pay(Member current, long id) {
        TradeOrder order = requireOrder(id);
        if (!order.getPurchaserId().equals(current.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有买家可以付款");
        }
        if (orderDao.markPaid(id, LocalDateTime.now()) == 0) {
            throw new BizException(ErrorCode.CONFLICT, "订单状态已变化，不能付款");
        }
    }

    /** 卖家标记已交付 */
    public void handover(Member current, long id) {
        TradeOrder order = requireOrder(id);
        if (!order.getOwnerId().equals(current.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有卖家可以标记交付");
        }
        if (orderDao.markHandover(id, LocalDateTime.now()) == 0) {
            throw new BizException(ErrorCode.CONFLICT, "订单状态已变化，不能交付");
        }
    }

    /** 买家确认收货，交易完成 */
    public void finish(Member current, long id) {
        TradeOrder order = requireOrder(id);
        if (!order.getPurchaserId().equals(current.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有买家可以确认收货");
        }
        if (orderDao.markFinished(id, LocalDateTime.now()) == 0) {
            throw new BizException(ErrorCode.CONFLICT, "订单状态已变化，不能确认收货");
        }
    }

    /** 取消订单，库存会自动加回去 */
    public void cancel(Member current, long id, String reason) {
        TradeOrder order = requireOrder(id);
        boolean related = order.getPurchaserId().equals(current.getId())
                || order.getOwnerId().equals(current.getId());
        if (!related) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权取消该订单");
        }
        String text = reason == null || reason.isBlank() ? "用户主动取消" : reason.trim();
        if (!orderDao.cancelOrder(id, text, LocalDateTime.now())) {
            throw new BizException(ErrorCode.CONFLICT, "该订单当前状态不能取消");
        }
    }

    /** 后台订单列表 */
    public PageData<OrderVO> adminPage(String keyword, Integer orderState, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = orderDao.countForAdmin(keyword, orderState);
        List<OrderVO> records = orderDao.pageForAdmin(keyword, orderState, offset, pageSize);
        return PageData.of(pageNo, pageSize, total, records);
    }

    /** 找出超时未付款的订单并取消，由定时任务调用 */
    public int cancelTimeoutOrders(int minutes) {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(minutes);
        List<Long> ids = orderDao.findTimeoutOrderIds(deadline);
        int count = 0;
        for (Long id : ids) {
            if (orderDao.cancelOrder(id, "超过 " + minutes + " 分钟未付款，系统自动取消", LocalDateTime.now())) {
                count++;
            }
        }
        return count;
    }

    public OrderVO findVo(long id) {
        return orderDao.findVoById(id);
    }

    private TradeOrder requireOrder(long id) {
        TradeOrder order = orderDao.findById(id);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
