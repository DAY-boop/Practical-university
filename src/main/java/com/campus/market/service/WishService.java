package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.common.PageData;
import com.campus.market.dao.WishDao;
import com.campus.market.dto.WishForm;
import com.campus.market.model.Member;
import com.campus.market.model.PurchaseWish;
import com.campus.market.model.WishState;
import com.campus.market.vo.WishVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 求购信息相关的业务逻辑。
 */
public class WishService {

    private final WishDao wishDao = new WishDao();

    /** 公共求购列表，游客也能看，但看不到联系方式 */
    public PageData<WishVO> page(String keyword, int page, int size, boolean loggedIn) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = wishDao.countOpen(keyword);
        List<WishVO> records = wishDao.pageOpen(keyword, offset, pageSize);
        hideContact(records, loggedIn);
        return PageData.of(pageNo, pageSize, total, records);
    }

    /** 我的求购 */
    public PageData<WishVO> mine(long memberId, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = wishDao.countByMember(memberId);
        List<WishVO> records = wishDao.pageByMember(memberId, offset, pageSize);
        return PageData.of(pageNo, pageSize, total, records);
    }

    public WishVO detail(long id) {
        WishVO vo = wishDao.findVoById(id);
        if (vo == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "求购信息不存在");
        }
        return vo;
    }

    /** 发布求购 */
    public WishVO create(Member member, WishForm form) {
        String bookName = form.getBookName() == null ? "" : form.getBookName().trim();
        if (bookName.isEmpty()) {
            throw new BizException("请填写想求购的教材名称");
        }
        if (form.getExpectPrice() != null && form.getExpectPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("期望价格不能是负数");
        }
        PurchaseWish wish = new PurchaseWish();
        wish.setMemberId(member.getId());
        wish.setSubjectId(form.getSubjectId());
        wish.setBookName(bookName);
        wish.setWriter(trim(form.getWriter()));
        wish.setPressHouse(trim(form.getPressHouse()));
        wish.setCourseTitle(trim(form.getCourseTitle()));
        wish.setExpectPrice(form.getExpectPrice());
        wish.setWearLevel(form.getWearLevel());
        wish.setDetailText(trim(form.getDetailText()));
        wish.setContactInfo(trim(form.getContactInfo()));
        wish.setCampusArea(trim(form.getCampusArea()));
        wish.setWishState(WishState.OPEN.getCode());
        wish.setCreateTime(LocalDateTime.now());
        wish.setUpdateTime(LocalDateTime.now());
        long id = wishDao.insert(wish);
        return wishDao.findVoById(id);
    }

    /** 修改求购状态：已买到 / 关闭 / 重新打开 */
    public void changeState(Member current, long id, Integer wishState) {
        PurchaseWish wish = wishDao.findById(id);
        if (wish == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "求购信息不存在");
        }
        if (!wish.getMemberId().equals(current.getId()) && !current.isManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能修改自己的求购信息");
        }
        if (wishState == null || wishState < 0 || wishState > 2) {
            throw new BizException("求购状态不合法");
        }
        wishDao.updateState(id, wishState);
    }

    private void hideContact(List<WishVO> records, boolean loggedIn) {
        if (loggedIn) {
            return;
        }
        for (WishVO vo : records) {
            vo.setContactInfo(null);
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
