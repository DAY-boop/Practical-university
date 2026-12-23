package com.campus.market.dto;

import java.math.BigDecimal;

/**
 * 发布 / 修改教材的表单。
 */
public class TextbookForm {

    private Long subjectId;
    private String bookName;
    private String writer;
    private String pressHouse;
    private String isbnCode;
    private String printEdition;
    private String courseTitle;
    private Integer wearLevel;
    private BigDecimal listPrice;
    private BigDecimal salePrice;
    private Integer inventory;
    private String coverPath;
    private String introText;

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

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
}
