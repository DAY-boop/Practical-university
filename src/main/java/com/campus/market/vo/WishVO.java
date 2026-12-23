package com.campus.market.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 求购信息展示对象。
 * 联系方式只对已登录用户展示，游客看到的是空值。
 */
public class WishVO {

    private Long id;
    private Long memberId;
    private String memberName;
    private String memberAvatar;
    private Long subjectId;
    private String subjectName;
    private String bookName;
    private String writer;
    private String pressHouse;
    private String courseTitle;
    private BigDecimal expectPrice;
    private Integer wearLevel;
    private String wearLabel;
    private String detailText;
    private String contactInfo;
    private String campusArea;
    private Integer wishState;
    private String wishStateLabel;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMemberAvatar() { return memberAvatar; }
    public void setMemberAvatar(String memberAvatar) { this.memberAvatar = memberAvatar; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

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

    public String getWearLabel() { return wearLabel; }
    public void setWearLabel(String wearLabel) { this.wearLabel = wearLabel; }

    public String getDetailText() { return detailText; }
    public void setDetailText(String detailText) { this.detailText = detailText; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getCampusArea() { return campusArea; }
    public void setCampusArea(String campusArea) { this.campusArea = campusArea; }

    public Integer getWishState() { return wishState; }
    public void setWishState(Integer wishState) { this.wishState = wishState; }

    public String getWishStateLabel() { return wishStateLabel; }
    public void setWishStateLabel(String wishStateLabel) { this.wishStateLabel = wishStateLabel; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
