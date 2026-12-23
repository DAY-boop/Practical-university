package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.dto.ImageForm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

/**
 * 图片上传业务。
 * 前端把图片读成 Base64 传过来，这里解码后保存到 uploads 目录，
 * 再把可以访问的地址返回给前端。
 */
public class UploadService {

    private static final String[] ALLOWED = {"png", "jpg", "jpeg", "gif", "webp"};

    /** 保存图片，返回形如 api/uploads/xxxx.png 的地址 */
    public String saveImage(ImageForm form) {
        String base64 = form.getContentBase64();
        if (base64 == null || base64.isBlank()) {
            throw new BizException("没有收到图片内容");
        }
        int comma = base64.indexOf(',');
        if (base64.startsWith("data:") && comma > 0) {
            base64 = base64.substring(comma + 1);
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new BizException("图片内容解析失败，请重新选择图片");
        }
        if (bytes.length > 8 * 1024 * 1024) {
            throw new BizException("图片不能超过 8MB");
        }

        String ext = extensionOf(form.getFileName());
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = Paths.get(uploadDir());
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(fileName), bytes);
        } catch (IOException e) {
            throw new IllegalStateException("保存图片失败", e);
        }
        return "api/uploads/" + fileName;
    }

    /** 读取图片字节，供访问接口返回 */
    public byte[] readImage(String fileName) {
        if (fileName == null || !fileName.matches("[A-Za-z0-9._-]+")) {
            throw new BizException("文件名不合法");
        }
        Path path = Paths.get(uploadDir()).resolve(fileName);
        if (!Files.exists(path)) {
            throw new BizException("图片不存在");
        }
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new IllegalStateException("读取图片失败", e);
        }
    }

    /** 根据扩展名返回 Content-Type */
    public String contentTypeOf(String fileName) {
        String ext = extensionOf(fileName);
        if ("png".equals(ext)) {
            return "image/png";
        }
        if ("gif".equals(ext)) {
            return "image/gif";
        }
        if ("webp".equals(ext)) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    private String extensionOf(String fileName) {
        String name = fileName == null ? "" : fileName;
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "jpg" : name.substring(dot + 1).toLowerCase();
        for (String allowed : ALLOWED) {
            if (allowed.equals(ext)) {
                return "jpeg".equals(ext) ? "jpg" : ext;
            }
        }
        return "jpg";
    }

    /** 上传目录：部署到 Tomcat 时放在 Tomcat 目录下，避免受启动工作目录影响 */
    private String uploadDir() {
        String configured = System.getProperty("upload.dir");
        if (configured != null && !configured.isBlank()) {
            return configured;
        }
        String catalinaBase = System.getProperty("catalina.base");
        if (catalinaBase != null && !catalinaBase.isBlank()) {
            return catalinaBase + "/campus-uploads";
        }
        return "uploads";
    }
}
