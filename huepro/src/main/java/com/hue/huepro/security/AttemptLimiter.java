package com.hue.huepro.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts attempts per key inside a fixed window. It lives in memory, so it is per
 * server instance: fine for one server, swap for Redis if you run several.
 */
@Component
public class AttemptLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private record Window(Instant start, int count, Duration length) {}

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired
    public AttemptLimiter() {
        this(Clock.systemUTC());
    }

    AttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    public boolean isBlocked(String key, int max) {
        Window current = windows.get(key);
        if (current == null) return false;
        if (expired(current)) {
            windows.remove(key, current);
            return false;
        }
        return current.count() >= max;
    }

    public void record(String key, Duration window) {
        Window fresh = new Window(clock.instant(), 1, window);
        windows.merge(key, fresh, (old, replacement) ->
                expired(old) ? replacement : new Window(old.start(), old.count() + 1, old.length()));

        // Keeps memory bounded if someone floods the endpoint with different keys
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.values().removeIf(this::expired);
        }
    }

    public void reset(String key) {
        windows.remove(key);
    }

    private boolean expired(Window window) {
        return window.start().plus(window.length()).isBefore(clock.instant());
    }
}