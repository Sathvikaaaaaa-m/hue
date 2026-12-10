package com.hue.huepro.controller;

import com.hue.huepro.service.UnsplashService;
import com.hue.huepro.security.AttemptLimiter;
import com.hue.huepro.exception.RateLimitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;

@RestController
@RequestMapping("/api/unsplash")
public class UnsplashController {

    private static final Logger log =
            LoggerFactory.getLogger(UnsplashController.class);

    private final UnsplashService unsplashService;
    private final AttemptLimiter searchLimiter = new AttemptLimiter();

    public UnsplashController(UnsplashService unsplashService) {
        this.unsplashService = unsplashService;
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchImages(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int perPage,
            Authentication authentication) {

        if (query.isBlank() || query.length() > 100) {
            return ResponseEntity.badRequest()
                    .body("Query must be 1 to 100 characters");
        }

        String key = authentication.getPrincipal().toString();

        if (!searchLimiter.tryAcquire(
                key, 10, Duration.ofMinutes(1))) {
            throw new RateLimitException(
                    "Too many image searches. Try again in a minute."
            );
        }

        try {
            return ResponseEntity.ok(
                    unsplashService.searchImages(
                            query.trim(), page, perPage
                    )
            );
        } catch (HttpStatusCodeException e) {

            log.warn("Unsplash call failed: {}", e.getStatusCode());

            if (e.getStatusCode().value() == 403
                    || e.getStatusCode().value() == 429) {
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body("Image search limit reached or access restricted. Try again later.");
            }

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Image search is unavailable");

        } catch (ResourceAccessException e) {

            log.warn("Unsplash unreachable or timed out");

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Image search is not responding");
        }
    }
}