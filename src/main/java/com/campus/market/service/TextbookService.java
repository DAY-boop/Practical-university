package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.common.PageData;
import com.campus.market.dao.BookmarkDao;
import com.campus.market.dao.ReviewDao;
import com.campus.market.dao.SubjectDao;
import com.campus.market.dao.TextbookDao;
import com.campus.market.dto.TextbookForm;
import com.campus.market.model.Member;
import com.campus.market.model.ShelfState;
import com.campus.market.model.Textbook;
import com.campus.market.model.WearLevel;
import com.campus.market.vo.TextbookVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 教材相关的业务逻辑：浏览、发布、修改、上架与下架。
 */
public class TextbookService {

    private final TextbookDao textbookDao = new TextbookDao();
    private final SubjectDao subjectDao = new SubjectDao();
    private final BookmarkDao bookmarkDao = new BookmarkDao();
    private final ReviewDao reviewDao = new ReviewDao();

    /** 首页列表 */
    public PageData<TextbookVO> search(String keyword, Long subjectId, Integer wearLevel,
                                       BigDecimal minPrice, BigDecimal maxPrice, String sort,
                                       int page, int size, Long currentMemberId) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 12 : size;
        int offset = (pageNo - 1) * pageSize;

        long total = textbookDao.countOnSale(keyword, subjectId, wearLevel, minPrice, maxPrice);
        List<TextbookVO> list = textbookDao.pageOnSale(keyword, subjectId, wearLevel,
                minPrice, maxPrice, sort, offset, pageSize);
        markBookmarked(list, currentMemberId);
        return PageData.of(pageNo, pageSize, total, list);
    }

    /** 教材详情，同时把浏览量加一 */
    public TextbookVO detail(long id, Long currentMemberId) {
        TextbookVO vo = textbookDao.findVoById(id);
        if (vo == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "教材不存在或已被删除");
        }
        textbookDao.increaseBrowse(id);
        vo.setBrowseCount(vo.getBrowseCount() + 1);
        vo.setReviewCount(reviewDao.countByTextbook(id));
        vo.setAvgStar(reviewDao.avgStarByTextbook(id));
        if (currentMemberId != null) {
            vo.setBookmarked(bookmarkDao.exists(currentMemberId, id));
        }
        return vo;
    }

    /** 发布教材 */
    public TextbookVO create(Member owner, TextbookForm form) {
        Textbook book = buildBook(form, null);
        book.setOwnerId(owner.getId());
        book.setShelfState(ShelfState.ON_SALE.getCode());
        book.setCreateTime(LocalDateTime.now());
        book.setModifyTime(LocalDateTime.now());
        long id = textbookDao.insert(book);
        return textbookDao.findVoById(id);
    }

    /** 修改教材，只有发布者本人可以改 */
    public TextbookVO update(Member current, long id, TextbookForm form) {
        Textbook exist = textbookDao.findById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "教材不存在");
        }
        if (!exist.getOwnerId().equals(current.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能修改自己发布的教材");
        }
        Textbook book = buildBook(form, exist);
        book.setId(id);
        book.setModifyTime(LocalDateTime.now());
        textbookDao.update(book);
        return textbookDao.findVoById(id);
    }

    /** 我发布的教材 */
    public PageData<TextbookVO> mine(long ownerId, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = textbookDao.countByOwner(ownerId);
        List<TextbookVO> list = textbookDao.pageByOwner(ownerId, offset, pageSize);
        return PageData.of(pageNo, pageSize, total, list);
    }

    /** 上架 / 下架 */
    public void changeShelf(Member current, long id, Integer shelfState) {
        Textbook book = textbookDao.findById(id);
        if (book == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "教材不存在");
        }
        boolean isOwner = book.getOwnerId().equals(current.getId());
        if (!isOwner && !current.isManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能管理自己发布的教材");
        }
        if (shelfState == null
                || (shelfState != ShelfState.ON_SALE.getCode() && shelfState != ShelfState.OFF_SHELF.getCode())) {
            throw new BizException("上架状态只能是 1 在售或 2 下架");
        }
        if (shelfState == ShelfState.ON_SALE.getCode() && book.getInventory() != null && book.getInventory() <= 0) {
            throw new BizException("库存为 0，请先修改库存数量");
        }
        textbookDao.updateShelfState(id, shelfState);
    }

    /** 后台教材列表 */
    public PageData<TextbookVO> adminPage(String keyword, Integer shelfState, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = textbookDao.countForAdmin(keyword, shelfState);
        List<TextbookVO> list = textbookDao.pageForAdmin(keyword, shelfState, offset, pageSize);
        return PageData.of(pageNo, pageSize, total, list);
    }

    /** 后台强制上架 / 下架 */
    public void adminChangeShelf(long id, Integer shelfState) {
        if (shelfState == null || shelfState < 1 || shelfState > 3) {
            throw new BizException("上架状态不合法");
        }
        if (textbookDao.findById(id) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "教材不存在");
        }
        textbookDao.updateShelfState(id, shelfState);
    }

    private Textbook buildBook(TextbookForm form, Textbook exist) {
        String bookName = trim(form.getBookName());
        if (bookName.isEmpty()) {
            throw new BizException("请填写教材名称");
        }
        if (form.getSubjectId() == null || subjectDao.findById(form.getSubjectId()) == null) {
            throw new BizException("请选择所属学科");
        }
        if (form.getSalePrice() == null || form.getSalePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("请填写正确的售价");
        }
        int wearLevel = form.getWearLevel() == null ? WearLevel.NORMAL.getCode() : form.getWearLevel();
        if (wearLevel < 1 || wearLevel > 5) {
            throw new BizException("新旧程度不合法");
        }
        int inventory = form.getInventory() == null ? 1 : form.getInventory();
        if (inventory < 1) {
            throw new BizException("库存至少为 1 本");
        }
        String intro = form.getIntroText() == null ? "" : form.getIntroText().trim();
        if (intro.length() > 2000) {
            throw new BizException("教材描述不能超过 2000 字");
        }

        Textbook book = exist == null ? new Textbook() : exist;
        book.setSubjectId(form.getSubjectId());
        book.setBookName(bookName);
        book.setWriter(trim(form.getWriter()));
        book.setPressHouse(trim(form.getPressHouse()));
        book.setIsbnCode(trim(form.getIsbnCode()));
        book.setPrintEdition(trim(form.getPrintEdition()));
        book.setCourseTitle(trim(form.getCourseTitle()));
        book.setWearLevel(wearLevel);
        book.setListPrice(form.getListPrice());
        book.setSalePrice(form.getSalePrice());
        book.setInventory(inventory);
        book.setCoverPath(trim(form.getCoverPath()));
        book.setIntroText(intro);
        return book;
    }

    private void markBookmarked(List<TextbookVO> list, Long currentMemberId) {
        if (currentMemberId == null) {
            return;
        }
        for (TextbookVO vo : list) {
            vo.setBookmarked(bookmarkDao.exists(currentMemberId, vo.getId()));
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
