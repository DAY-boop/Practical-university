package com.campus.market.vo;

import java.math.BigDecimal;

/**
 * 后台首页的统计数字。
 */
public class OverviewVO {

    private long memberCount;
    private long textbookCount;
    private long onSaleCount;
    private long orderCount;
    private long finishedOrderCount;
    private long wishCount;
    private long todayOrderCount;
    private BigDecimal turnover;

    public long getMemberCount() { return memberCount; }
    public void setMemberCount(long memberCount) { this.memberCount = memberCount; }

    public long getTextbookCount() { return textbookCount; }
    public void setTextbookCount(long textbookCount) { this.textbookCount = textbookCount; }

    public long getOnSaleCount() { return onSaleCount; }
    public void setOnSaleCount(long onSaleCount) { this.onSaleCount = onSaleCount; }

    public long getOrderCount() { return orderCount; }
    public void setOrderCount(long orderCount) { this.orderCount = orderCount; }

    public long getFinishedOrderCount() { return finishedOrderCount; }
    public void setFinishedOrderCount(long finishedOrderCount) { this.finishedOrderCount = finishedOrderCount; }

    public long getWishCount() { return wishCount; }
    public void setWishCount(long wishCount) { this.wishCount = wishCount; }

    public long getTodayOrderCount() { return todayOrderCount; }
    public void setTodayOrderCount(long todayOrderCount) { this.todayOrderCount = todayOrderCount; }

    public BigDecimal getTurnover() { return turnover; }
    public void setTurnover(BigDecimal turnover) { this.turnover = turnover; }
}
