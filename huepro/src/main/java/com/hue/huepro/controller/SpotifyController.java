package com.hue.huepro.controller;

import com.hue.huepro.service.SpotifyService;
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
@RequestMapping("/api/spotify")
public class SpotifyController {

    private static final Logger log = LoggerFactory.getLogger(SpotifyController.class);

    private final SpotifyService spotifyService;

    public SpotifyController(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String q,
                                    @RequestParam(defaultValue = "10") int limit) {
        if (q.isBlank() || q.length() > 100) {
            return ResponseEntity.badRequest().body("Query must be 1 to 100 characters");
        }
        try {
            return ResponseEntity.ok(spotifyService.searchTracks(q.trim(), limit));
        } catch (HttpStatusCodeException e) {
            // Details stay in the server log, the client only learns the status
            log.warn("Spotify call failed: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Spotify returned " + e.getStatusCode().value());
        } catch (ResourceAccessException | IllegalStateException e) {
            log.warn("Spotify unreachable: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Spotify is not responding");
        }
    }
}