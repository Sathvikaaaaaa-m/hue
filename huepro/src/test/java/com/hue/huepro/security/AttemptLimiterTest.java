package com.hue.huepro.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttemptLimiterTest {

    private static final Duration WINDOW = Duration.ofMinutes(15);

    private static class TestClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration amount) {
            now = now.plus(amount);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private final TestClock clock = new TestClock();
    private final AttemptLimiter limiter = new AttemptLimiter(clock);

    @Test
    void blocksOnlyAfterTheMaximumNumberOfAttempts() {
        for (int i = 0; i < 4; i++) limiter.record("a", WINDOW);
        assertFalse(limiter.isBlocked("a", 5));

        limiter.record("a", WINDOW);
        assertTrue(limiter.isBlocked("a", 5));
    }

    @Test
    void theBlockEndsWhenTheWindowPasses() {
        for (int i = 0; i < 5; i++) limiter.record("a", WINDOW);
        assertTrue(limiter.isBlocked("a", 5));

        clock.advance(WINDOW.plusSeconds(1));
        assertFalse(limiter.isBlocked("a", 5));
    }

    @Test
    void resetClearsTheCount() {
        for (int i = 0; i < 5; i++) limiter.record("a", WINDOW);
        limiter.reset("a");

        assertFalse(limiter.isBlocked("a", 5));
    }

    @Test
    void keysAreCountedSeparately() {
        for (int i = 0; i < 5; i++) limiter.record("a", WINDOW);

        assertTrue(limiter.isBlocked("a", 5));
        assertFalse(limiter.isBlocked("b", 5));
    }
}