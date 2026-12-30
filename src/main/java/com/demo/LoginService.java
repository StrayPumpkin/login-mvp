package com.demo;

import java.time.Duration;
import java.util.function.LongSupplier;

public class LoginService {
    private static final String VALID_USER = "admin";
    private static final String VALID_PASS = "password123";
    private static final int MAX_FAILURES = 3;
    private static final long LOCK_NANOS = Duration.ofMinutes(5).toNanos();

    private final LongSupplier nanoTime;
    private int failures;
    private long lockedAt;

    public LoginService() {
        this(System::nanoTime);
    }

    LoginService(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
    }

    public synchronized String login(String username, String password) {
        if (!VALID_USER.equals(username) || password == null || password.isEmpty()) {
            return null;
        }

        long now = nanoTime.getAsLong();
        if (failures >= MAX_FAILURES) {
            if (now - lockedAt < LOCK_NANOS) {
                return null;
            }
            failures = 0;
        }

        if (!VALID_PASS.equals(password)) {
            if (++failures == MAX_FAILURES) {
                lockedAt = now;
            }
            return null;
        }

        failures = 0;
        return "TOKEN-" + System.currentTimeMillis();
    }
}
