package com.demo;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginServiceTest {
    private long nowNanos;
    private final LoginService service = new LoginService(() -> nowNanos);

    @AfterEach
    void clearState() {
        LoginService.resetForTests();
    }

    @Test
    @DisplayName("AC-5/6 同一账号跨实例累计失败并共享锁定状态")
    void sharesLockAcrossInstances() {
        LoginService other = new LoginService();
        LoginService first = new LoginService();
        assertNull(first.login("admin", "wrongpass"));
        assertNull(other.login("admin", "wrongpass"));
        assertNull(first.login("admin", "wrongpass"));
        assertNull(new LoginService().login("admin", "password123"));
    }

    @Test
    @DisplayName("TC-001 AC-1 正确凭证返回 Token")
    void validLoginReturnsToken() {
        String token = service.login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
    }

    @Test
    @DisplayName("TC-002 AC-2 错误密码返回 null")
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
    @DisplayName("TC-003 AC-3 用户名为 null 或空字符串时返回 null")
    void missingUsernameReturnsNull(String username) {
        assertNull(service.login(username, "password123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("TC-003 AC-3 密码为 null 或空字符串时返回 null")
    void missingPasswordReturnsNull(String password) {
        assertNull(service.login("admin", password));
    }

    @Test
    @DisplayName("TC-004 AC-4 用户名不存在时返回 null")
    void unknownUserReturnsNull() {
        assertNull(service.login("unknown_user", "password123"));
    }

    private void failThreeTimes() {
        for (int i = 0; i < 3; i++) {
            assertNull(service.login("admin", "wrongpass"));
        }
    }

    @Test
    @DisplayName("TC-005 AC-5 连续输错三次后立即锁定")
    void locksOnThirdFailure() {
        failThreeTimes();
        assertNull(service.login("admin", "password123"));
    }

    @Test
    @DisplayName("TC-006 AC-6 锁定期间拒绝正确密码")
    void rejectsValidCredentialsWhileLocked() {
        failThreeTimes();
        nowNanos = Duration.ofMinutes(1).toNanos();
        assertNull(service.login("admin", "password123"));
        nowNanos = Duration.ofSeconds(299).toNanos();
        assertNull(service.login("admin", "password123"));
    }

    @Test
    @DisplayName("TC-007 AC-7 登录成功后清零失败次数")
    void successResetsFailures() {
        for (int round = 0; round < 2; round++) {
            assertNull(service.login("admin", "wrongpass"));
            assertNull(service.login("admin", "wrongpass"));
            assertTrue(service.login("admin", "password123").startsWith("TOKEN-"));
        }
    }

    @Test
    @DisplayName("TC-008 AC-8 从第三次失败起满五分钟自动解锁")
    void unlocksAtFiveMinutes() {
        assertNull(service.login("admin", "wrongpass"));
        nowNanos = Duration.ofSeconds(10).toNanos();
        assertNull(service.login("admin", "wrongpass"));
        assertNull(service.login("admin", "wrongpass"));
        nowNanos = Duration.ofSeconds(310).toNanos() - 1;
        assertNull(service.login("admin", "password123"));
        nowNanos++;
        assertTrue(service.login("admin", "password123").startsWith("TOKEN-"));
    }

    @Test
    @DisplayName("TC-009 第四次输错不延长锁定，过期后重新计数")
    void lockedFailureDoesNotExtendLock() {
        failThreeTimes();
        nowNanos = Duration.ofSeconds(299).toNanos();
        assertNull(service.login("admin", "wrongpass"));
        nowNanos = Duration.ofMinutes(5).toNanos();
        assertNull(service.login("admin", "wrongpass"));
        assertNull(service.login("admin", "wrongpass"));
        assertNotNull(service.login("admin", "password123"));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {" ", "password12", "password1234", "password12!"})
    @DisplayName("TC-010 密码长度相邻值、空格及特殊字符不匹配")
    void rejectsNearMatches(String password) {
        assertNull(service.login("admin", password));
    }

    @Test
    @DisplayName("TC-011 无效账号与空输入不累计有效账号失败次数")
    void invalidInputsDoNotLockAccount() {
        assertNull(service.login("admin", "wrongpass"));
        assertNull(service.login("admin", "wrongpass"));
        assertNull(service.login(" ", "wrongpass"));
        assertNull(service.login("x".repeat(1024), "wrongpass"));
        assertNull(service.login("admin", ""));
        assertNotNull(service.login("admin", "password123"));
    }
}
