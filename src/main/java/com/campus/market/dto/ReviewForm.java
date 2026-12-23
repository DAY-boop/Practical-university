package com.campus.market.dto;

/**
 * 提交评价的表单。
 */
public class ReviewForm {

    private Long orderId;
    private Integer starLevel;
    private String reviewText;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Integer getStarLevel() { return starLevel; }
    public void setStarLevel(Integer starLevel) { this.starLevel = starLevel; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }
}
