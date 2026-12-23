package com.campus.market.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单展示对象。
 */
public class OrderVO {

    private Long id;
    private String tradeNo;
    private Long purchaserId;
    private String purchaserName;
    private Long ownerId;
    private String ownerName;
    private BigDecimal amountTotal;
    private Integer orderState;
    private String orderStateLabel;
    private String meetSpot;
    private String contactInfo;
    private String buyerNote;
    private String voidReason;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime handoverTime;
    private LocalDateTime finishTime;
    private Boolean reviewed;
    private List<OrderLineVO> lines = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTradeNo() { return tradeNo; }
    public void setTradeNo(String tradeNo) { this.tradeNo = tradeNo; }

    public Long getPurchaserId() { return purchaserId; }
    public void setPurchaserId(Long purchaserId) { this.purchaserId = purchaserId; }

    public String getPurchaserName() { return purchaserName; }
    public void setPurchaserName(String purchaserName) { this.purchaserName = purchaserName; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public BigDecimal getAmountTotal() { return amountTotal; }
    public void setAmountTotal(BigDecimal amountTotal) { this.amountTotal = amountTotal; }

    public Integer getOrderState() { return orderState; }
    public void setOrderState(Integer orderState) { this.orderState = orderState; }

    public String getOrderStateLabel() { return orderStateLabel; }
    public void setOrderStateLabel(String orderStateLabel) { this.orderStateLabel = orderStateLabel; }

    public String getMeetSpot() { return meetSpot; }
    public void setMeetSpot(String meetSpot) { this.meetSpot = meetSpot; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getBuyerNote() { return buyerNote; }
    public void setBuyerNote(String buyerNote) { this.buyerNote = buyerNote; }

    public String getVoidReason() { return voidReason; }
    public void setVoidReason(String voidReason) { this.voidReason = voidReason; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getPayTime() { return payTime; }
    public void setPayTime(LocalDateTime payTime) { this.payTime = payTime; }

    public LocalDateTime getHandoverTime() { return handoverTime; }
    public void setHandoverTime(LocalDateTime handoverTime) { this.handoverTime = handoverTime; }

    public LocalDateTime getFinishTime() { return finishTime; }
    public void setFinishTime(LocalDateTime finishTime) { this.finishTime = finishTime; }

    public Boolean getReviewed() { return reviewed; }
    public void setReviewed(Boolean reviewed) { this.reviewed = reviewed; }

    public List<OrderLineVO> getLines() { return lines; }
    public void setLines(List<OrderLineVO> lines) { this.lines = lines; }
}
