
package com.hue.huepro.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class AttemptLimiter {

    private static final int MAX_ENTRIES = 10_000;

    private record Window(
            Instant start,
            int count,
            Duration length
    ) {}

    private final Map<String, Window> windows = new HashMap<>();
    private final Clock clock;

    @Autowired
    public AttemptLimiter() {
        this(Clock.systemUTC());
    }

    AttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized boolean isBlocked(String key, int max) {
        Window current = windows.get(key);

        if (current == null) return false;

        if (expired(current)) {
            windows.remove(key);
            return false;
        }

        return current.count() >= max;
    }

    public synchronized boolean tryAcquire(
            String key, int max, Duration window
    ) {
        if (isBlocked(key, max)) {
            return false;
        }

        if (!windows.containsKey(key)
                && windows.size() >= MAX_ENTRIES) {

            windows.values().removeIf(this::expired);

            if (windows.size() >= MAX_ENTRIES) {
                return false;
            }
        }

        record(key, window);
        return true;
    }

    public synchronized void record(String key, Duration window) {
        Window current = windows.get(key);

        if (current == null || expired(current)) {

            if (current == null && windows.size() >= MAX_ENTRIES) {
                windows.values().removeIf(this::expired);

                if (windows.size() >= MAX_ENTRIES) {
                    return;
                }
            }

            windows.put(key, new Window(clock.instant(), 1, window));

        } else {
            windows.put(key, new Window(
                    current.start(),
                    current.count() + 1,
                    current.length()
            ));
        }
    }

    public synchronized void reset(String key) {
        windows.remove(key);
    }

    private boolean expired(Window window) {
        return !clock.instant().isBefore(
                window.start().plus(window.length())
        );
    }
}
