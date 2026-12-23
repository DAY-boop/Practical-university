package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.dao.OrderDao;
import com.campus.market.dao.ReviewDao;
import com.campus.market.dto.ReviewForm;
import com.campus.market.model.BookReview;
import com.campus.market.model.Member;
import com.campus.market.model.OrderState;
import com.campus.market.vo.OrderLineVO;
import com.campus.market.vo.OrderVO;
import com.campus.market.vo.ReviewVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价相关的业务逻辑：交易完成后，买卖双方可以互相评价一次。
 */
public class ReviewService {

    private final ReviewDao reviewDao = new ReviewDao();
    private final OrderDao orderDao = new OrderDao();

    /** 某本教材的评价列表 */
    public List<ReviewVO> listByTextbook(long textbookId) {
        return reviewDao.listByTextbook(textbookId);
    }

    /** 我写过的评价 */
    public List<ReviewVO> listMine(long memberId) {
        return reviewDao.listByWriter(memberId);
    }

    /** 提交评价 */
    public void create(Member writer, ReviewForm form) {
        if (form.getOrderId() == null) {
            throw new BizException("缺少订单信息");
        }
        OrderVO order = orderDao.findVoById(form.getOrderId());
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (order.getOrderState() != OrderState.FINISHED.getCode()) {
            throw new BizException("订单完成后才能评价");
        }
        boolean isBuyer = order.getPurchaserId().equals(writer.getId());
        boolean isSeller = order.getOwnerId().equals(writer.getId());
        if (!isBuyer && !isSeller) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有订单双方可以评价");
        }
        if (reviewDao.existsByOrderAndWriter(order.getId(), writer.getId())) {
            throw new BizException(ErrorCode.CONFLICT, "你已经评价过这笔订单了");
        }
        int star = form.getStarLevel() == null ? 5 : form.getStarLevel();
        if (star < 1 || star > 5) {
            throw new BizException("评分需要在 1 到 5 星之间");
        }

        BookReview review = new BookReview();
        review.setOrderId(order.getId());
        review.setTextbookId(order.getLines().isEmpty() ? 0L : order.getLines().get(0).getTextbookId());
        review.setWriterId(writer.getId());
        review.setTargetId(isBuyer ? order.getOwnerId() : order.getPurchaserId());
        review.setStarLevel(star);
        review.setReviewText(form.getReviewText() == null ? "" : form.getReviewText().trim());
        review.setCreateTime(LocalDateTime.now());
        reviewDao.insert(review);
    }

    /** 判断某个订单是否已有明细，供其它地方复用 */
    public boolean hasLine(OrderVO order) {
        List<OrderLineVO> lines = order.getLines();
        return lines != null && !lines.isEmpty();
    }
}
