package com.campus.market.model;

import java.math.BigDecimal;

/**
 * 订单明细实体，对应 order_line 表。
 * 保存下单那一刻的书名和价格，卖家之后改价不会影响历史订单。
 */
public class OrderLine {

    private Long id;
    private Long orderId;
    private Long textbookId;
    private String bookNameSnap;
    private String coverSnap;
    private BigDecimal priceSnap;
    private Integer quantity;
    private BigDecimal lineTotal;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getTextbookId() {
        return textbookId;
    }

    public void setTextbookId(Long textbookId) {
        this.textbookId = textbookId;
    }

    public String getBookNameSnap() {
        return bookNameSnap;
    }

    public void setBookNameSnap(String bookNameSnap) {
        this.bookNameSnap = bookNameSnap;
    }

    public String getCoverSnap() {
        return coverSnap;
    }

    public void setCoverSnap(String coverSnap) {
        this.coverSnap = coverSnap;
    }

    public BigDecimal getPriceSnap() {
        return priceSnap;
    }

    public void setPriceSnap(BigDecimal priceSnap) {
        this.priceSnap = priceSnap;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
}
