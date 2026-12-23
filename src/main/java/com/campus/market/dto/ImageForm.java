package com.campus.market.dto;

/**
 * 图片上传表单：前端把图片压缩后转成 Base64 字符串提交。
 */
public class ImageForm {

    private String fileName;
    private String contentBase64;

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getContentBase64() { return contentBase64; }
    public void setContentBase64(String contentBase64) { this.contentBase64 = contentBase64; }
}
