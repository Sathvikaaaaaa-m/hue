
package com.hue.huepro.controller;

import com.hue.huepro.dto.request.LoginRequest;
import com.hue.huepro.dto.request.RegisterRequest;
import com.hue.huepro.dto.response.AuthResponse;
import com.hue.huepro.exception.RateLimitException;
import com.hue.huepro.security.AttemptLimiter;
import com.hue.huepro.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int MAX_IP_LOGIN_ATTEMPTS = 30;
    private static final Duration LOGIN_WINDOW =
            Duration.ofMinutes(15);

    private static final int MAX_REGISTRATIONS = 10;
    private static final Duration REGISTER_WINDOW =
            Duration.ofHours(1);

    private final AuthService authService;
    private final AttemptLimiter limiter;

    public AuthController(
            AuthService authService,
            AttemptLimiter limiter
    ) {
        this.authService = authService;
        this.limiter = limiter;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest http
    ) {
        String key = "register:" + http.getRemoteAddr();

        if (!limiter.tryAcquire(
                key, MAX_REGISTRATIONS, REGISTER_WINDOW
        )) {
            throw new RateLimitException(
                    "Too many sign-ups from this network. Try again later."
            );
        }

        try {
            AuthResponse response = authService.register(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest http
    ) {
        String ip = http.getRemoteAddr();

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String ipKey = "login-ip:" + ip;
        String accountKey = "login-account:" + ip + ":" + email;

        if (!limiter.tryAcquire(
                ipKey, MAX_IP_LOGIN_ATTEMPTS, LOGIN_WINDOW
        )) {
            throw new RateLimitException(
                    "Too many login attempts from this network. Try again later."
            );
        }

        if (!limiter.tryAcquire(
                accountKey, MAX_LOGIN_ATTEMPTS, LOGIN_WINDOW
        )) {
            throw new RateLimitException(
                    "Too many login attempts. Try again in a few minutes."
            );
        }

        try {
            AuthResponse response = authService.login(request);

            limiter.reset(accountKey);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }
    }
}
