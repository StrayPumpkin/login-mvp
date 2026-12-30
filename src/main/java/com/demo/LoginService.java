package com.demo;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

public class LoginService {
    private static final String VALID_USER = "admin";
    private static final String VALID_PASS = "password123";
    private static final int MAX_FAILURES = 3;
    private static final long LOCK_NANOS = Duration.ofMinutes(5).toNanos();

    private final LongSupplier nanoTime;
    private static final Map<String, Attempts> ATTEMPTS = new HashMap<>();

    private static class Attempts {
        int failures;
        long lockedAt;
    }

    static void resetForTests() {
        synchronized (ATTEMPTS) {
            ATTEMPTS.clear();
        }
    }

    public LoginService() {
        this(System::nanoTime);
    }

    LoginService(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
    }

    public String login(String username, String password) {
        if (!VALID_USER.equals(username) || password == null || password.isEmpty()) {
            return null;
        }

        // 所有实例共同保护检查、计数和解锁操作。
        synchronized (ATTEMPTS) {
            long now = nanoTime.getAsLong();
            Attempts state = ATTEMPTS.get(username);
            if (state != null && state.failures >= MAX_FAILURES) {
                if (now - state.lockedAt < LOCK_NANOS) {
                    return null;
                }
                ATTEMPTS.remove(username);
            }

            if (!VALID_PASS.equals(password)) {
                Attempts attempts = ATTEMPTS.computeIfAbsent(username, key -> new Attempts());
                if (++attempts.failures == MAX_FAILURES) {
                    attempts.lockedAt = now;
                }
                return null;
            }

            ATTEMPTS.remove(username);
            return "TOKEN-" + System.currentTimeMillis();
        }
    }
}
