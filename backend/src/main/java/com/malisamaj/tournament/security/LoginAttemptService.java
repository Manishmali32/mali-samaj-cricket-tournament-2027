package com.malisamaj.tournament.security;

import com.malisamaj.tournament.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Very small brute-force protection: after 5 failed logins for the same username within
 * 15 minutes, further attempts are rejected until the window passes. Kept in memory
 * (resets when the server restarts), which is enough for a registration site.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();

    public void checkAllowed(String username) {
        Deque<Instant> deque = failures.get(key(username));
        if (deque == null) {
            return;
        }
        synchronized (deque) {
            prune(deque);
            if (deque.size() >= MAX_FAILURES) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        "Too many failed login attempts. Please try again after 15 minutes.");
            }
        }
    }

    public void recordFailure(String username) {
        Deque<Instant> deque = failures.computeIfAbsent(key(username), k -> new ArrayDeque<>());
        synchronized (deque) {
            prune(deque);
            deque.addLast(Instant.now());
        }
    }

    public void recordSuccess(String username) {
        failures.remove(key(username));
    }

    private void prune(Deque<Instant> deque) {
        Instant cutoff = Instant.now().minus(WINDOW);
        while (!deque.isEmpty() && deque.peekFirst().isBefore(cutoff)) {
            deque.pollFirst();
        }
    }

    private String key(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
