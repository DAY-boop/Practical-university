package com.campus.market.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教材展示对象：比 Textbook 多了学科名、卖家昵称等页面需要的字段。
 */
public class TextbookVO {

    private Long id;
    private Long ownerId;
    private String ownerName;
    private String ownerAvatar;
    private Long subjectId;
    private String subjectName;
    private String bookName;
    private String writer;
    private String pressHouse;
    private String isbnCode;
    private String printEdition;
    private String courseTitle;
    private Integer wearLevel;
    private String wearLabel;
    private BigDecimal listPrice;
    private BigDecimal salePrice;
    private Integer inventory;
    private String coverPath;
    private String introText;
    private Integer shelfState;
    private String shelfLabel;
    private Integer browseCount;
    private LocalDateTime createTime;
    private Boolean bookmarked;
    private Long reviewCount;
    private Double avgStar;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerAvatar() { return ownerAvatar; }
    public void setOwnerAvatar(String ownerAvatar) { this.ownerAvatar = ownerAvatar; }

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

    public String getIsbnCode() { return isbnCode; }
    public void setIsbnCode(String isbnCode) { this.isbnCode = isbnCode; }

    public String getPrintEdition() { return printEdition; }
    public void setPrintEdition(String printEdition) { this.printEdition = printEdition; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public Integer getWearLevel() { return wearLevel; }
    public void setWearLevel(Integer wearLevel) { this.wearLevel = wearLevel; }

    public String getWearLabel() { return wearLabel; }
    public void setWearLabel(String wearLabel) { this.wearLabel = wearLabel; }

    public BigDecimal getListPrice() { return listPrice; }
    public void setListPrice(BigDecimal listPrice) { this.listPrice = listPrice; }

    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }

    public Integer getInventory() { return inventory; }
    public void setInventory(Integer inventory) { this.inventory = inventory; }

    public String getCoverPath() { return coverPath; }
    public void setCoverPath(String coverPath) { this.coverPath = coverPath; }

    public String getIntroText() { return introText; }
    public void setIntroText(String introText) { this.introText = introText; }

    public Integer getShelfState() { return shelfState; }
    public void setShelfState(Integer shelfState) { this.shelfState = shelfState; }

    public String getShelfLabel() { return shelfLabel; }
    public void setShelfLabel(String shelfLabel) { this.shelfLabel = shelfLabel; }

    public Integer getBrowseCount() { return browseCount; }
    public void setBrowseCount(Integer browseCount) { this.browseCount = browseCount; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Boolean getBookmarked() { return bookmarked; }
    public void setBookmarked(Boolean bookmarked) { this.bookmarked = bookmarked; }

    public Long getReviewCount() { return reviewCount; }
    public void setReviewCount(Long reviewCount) { this.reviewCount = reviewCount; }

    public Double getAvgStar() { return avgStar; }
    public void setAvgStar(Double avgStar) { this.avgStar = avgStar; }
}
