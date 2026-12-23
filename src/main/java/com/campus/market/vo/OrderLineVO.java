package com.campus.market.vo;

import java.math.BigDecimal;

/**
 * 订单里的一行教材信息。
 */
public class OrderLineVO {

    private Long textbookId;
    private String bookName;
    private String coverSnap;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal lineTotal;

    public Long getTextbookId() { return textbookId; }
    public void setTextbookId(Long textbookId) { this.textbookId = textbookId; }

    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }

    public String getCoverSnap() { return coverSnap; }
    public void setCoverSnap(String coverSnap) { this.coverSnap = coverSnap; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}
