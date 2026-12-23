package com.campus.market.dto;

/**
 * 下单表单。
 */
public class OrderForm {

    private Long textbookId;
    private Integer quantity;
    private String meetSpot;
    private String contactInfo;
    private String buyerNote;

    public Long getTextbookId() { return textbookId; }
    public void setTextbookId(Long textbookId) { this.textbookId = textbookId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getMeetSpot() { return meetSpot; }
    public void setMeetSpot(String meetSpot) { this.meetSpot = meetSpot; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getBuyerNote() { return buyerNote; }
    public void setBuyerNote(String buyerNote) { this.buyerNote = buyerNote; }
}
