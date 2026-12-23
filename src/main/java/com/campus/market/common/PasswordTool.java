package com.campus.market.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 密码工具：每个用户生成一个随机盐，再用 SHA-256(盐 + 密码) 存库。
 * 数据库里永远不保存明文密码。
 */
public final class PasswordTool {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private PasswordTool() {
    }

    /** 生成 16 位随机盐 */
    public static String newSalt() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[8];
        random.nextBytes(bytes);
        return toHex(bytes);
    }

    /** 计算摘要：sha256(盐 + 密码) */
    public static String digest(String rawPassword, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] input = (salt + rawPassword).getBytes(StandardCharsets.UTF_8);
            return toHex(md.digest(input));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    /** 校验密码是否与数据库里的摘要一致 */
    public static boolean matches(String rawPassword, String salt, String storedHash) {
        if (rawPassword == null || salt == null || storedHash == null) {
            return false;
        }
        return digest(rawPassword, salt).equalsIgnoreCase(storedHash);
    }

    private static String toHex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            chars[i * 2] = HEX[v >>> 4];
            chars[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(chars);
    }
}
