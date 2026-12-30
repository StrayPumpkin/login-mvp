package com.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginServiceTest {
    private final LoginService service = new LoginService();

    @Test
    @DisplayName("AC-1 正确凭证返回 Token")
    void validLoginReturnsToken() {
        String token = service.login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
    }

    @Test
    @DisplayName("AC-2 错误密码返回 null")
    void wrongPasswordReturnsNull() {
        assertAll(
                () -> assertNull(service.login("admin", "wrongpass")),
                () -> {
                    assertNotNull(service.login("admin", "password123"));
                    assertNull(service.login("admin", "wrongpass"), "上一次登录成功后仍须校验本次密码");
                });
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("AC-3 用户名为 null 或空字符串时返回 null")
    void missingUsernameReturnsNull(String username) {
        assertNull(service.login(username, "password123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("AC-3 密码为 null 或空字符串时返回 null")
    void missingPasswordReturnsNull(String password) {
        assertNull(service.login("admin", password));
    }

    @Test
    @DisplayName("AC-4 用户名不存在时返回 null")
    void unknownUserReturnsNull() {
        assertNull(service.login("unknown_user", "password123"));
    }
}
