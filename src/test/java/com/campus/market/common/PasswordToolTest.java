package com.campus.market.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 密码工具单元测试：同一个密码 + 不同盐，得到的摘要应该不同。
 */
class PasswordToolTest {

    @Test
    void 相同的盐与密码应该得到相同的摘要() {
        String salt = PasswordTool.newSalt();
        String first = PasswordTool.digest("123456", salt);
        String second = PasswordTool.digest("123456", salt);
        assertEquals(first, second);
        assertEquals(64, first.length());
    }

    @Test
    void 不同盐的摘要应该不同() {
        String first = PasswordTool.digest("123456", PasswordTool.newSalt());
        String second = PasswordTool.digest("123456", PasswordTool.newSalt());
        assertNotEquals(first, second);
    }

    @Test
    void 密码校验方法应该正确判断() {
        String salt = PasswordTool.newSalt();
        String hash = PasswordTool.digest("abc123456", salt);
        assertTrue(PasswordTool.matches("abc123456", salt, hash));
        assertFalse(PasswordTool.matches("abc12345", salt, hash));
        assertFalse(PasswordTool.matches(null, salt, hash));
    }
}
