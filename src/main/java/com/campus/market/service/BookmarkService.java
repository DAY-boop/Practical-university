package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.dao.BookmarkDao;
import com.campus.market.dao.TextbookDao;
import com.campus.market.vo.TextbookVO;

import java.util.List;

/**
 * 收藏相关的业务逻辑。
 */
public class BookmarkService {

    private final BookmarkDao bookmarkDao = new BookmarkDao();
    private final TextbookDao textbookDao = new TextbookDao();

    public List<TextbookVO> list(long memberId) {
        return bookmarkDao.listBooks(memberId);
    }

    public void add(long memberId, long textbookId) {
        if (textbookDao.findById(textbookId) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "教材不存在");
        }
        if (bookmarkDao.exists(memberId, textbookId)) {
            return;
        }
        bookmarkDao.add(memberId, textbookId);
    }

    public void remove(long memberId, long textbookId) {
        bookmarkDao.remove(memberId, textbookId);
    }
}
