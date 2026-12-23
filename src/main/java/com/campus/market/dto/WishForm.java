package com.campus.market.dto;

import java.math.BigDecimal;

/**
 * 发布求购信息的表单。
 */
public class WishForm {

    private Long subjectId;
    private String bookName;
    private String writer;
    private String pressHouse;
    private String courseTitle;
    private BigDecimal expectPrice;
    private Integer wearLevel;
    private String detailText;
    private String contactInfo;
    private String campusArea;

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }

    public String getWriter() { return writer; }
    public void setWriter(String writer) { this.writer = writer; }

    public String getPressHouse() { return pressHouse; }
    public void setPressHouse(String pressHouse) { this.pressHouse = pressHouse; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public BigDecimal getExpectPrice() { return expectPrice; }
    public void setExpectPrice(BigDecimal expectPrice) { this.expectPrice = expectPrice; }

    public Integer getWearLevel() { return wearLevel; }
    public void setWearLevel(Integer wearLevel) { this.wearLevel = wearLevel; }

    public String getDetailText() { return detailText; }
    public void setDetailText(String detailText) { this.detailText = detailText; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getCampusArea() { return campusArea; }
    public void setCampusArea(String campusArea) { this.campusArea = campusArea; }
}
