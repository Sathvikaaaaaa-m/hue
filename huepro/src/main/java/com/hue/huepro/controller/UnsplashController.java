package com.hue.huepro.controller;

import com.hue.huepro.service.UnsplashService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

@RestController
@RequestMapping("/api/unsplash")
public class UnsplashController {

    private static final Logger log = LoggerFactory.getLogger(UnsplashController.class);

    private final UnsplashService unsplashService;

    public UnsplashController(UnsplashService unsplashService) {
        this.unsplashService = unsplashService;
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchImages(@RequestParam String query,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "12") int perPage) {
        if (query.isBlank() || query.length() > 100) {
            return ResponseEntity.badRequest().body("Query must be 1 to 100 characters");
        }

        try {
            return ResponseEntity.ok(unsplashService.searchImages(query.trim(), page, perPage));
        } catch (HttpStatusCodeException e) {
            // Details stay in the server log, the client only learns what it can act on
            log.warn("Unsplash call failed: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode().value() == 403) {
                // Unsplash answers 403 when the hourly request quota is used up
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body("Image search limit reached. Try again later.");
            }
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Image search is unavailable");
        } catch (ResourceAccessException e) {
            log.warn("Unsplash unreachable or timed out: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Image search is not responding");
        }
    }
}