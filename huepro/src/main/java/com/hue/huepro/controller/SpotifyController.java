package com.hue.huepro.controller;

import com.hue.huepro.service.SpotifyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/spotify")
public class SpotifyController {

    private final SpotifyService spotifyService;

    public SpotifyController(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    // Returns the Spotify login URL — frontend redirects user here
    @GetMapping("/auth-url")
    public ResponseEntity<?> getAuthUrl() {
        String url = spotifyService.buildAuthorizationUrl();
        return ResponseEntity.ok(Map.of("url", url));
    }

    // Spotify redirects here after user approves — exchanges code for tokens
    @GetMapping("/callback")
    public ResponseEntity<?> handleCallback(@RequestParam String code,
                                             Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();

            Map<String, Object> tokens = spotifyService.exchangeCodeForTokens(code);
            String accessToken = (String) tokens.get("access_token");
            String refreshToken = (String) tokens.get("refresh_token");

            spotifyService.saveSpotifyTokens(userId, accessToken, refreshToken);

            return ResponseEntity.ok(Map.of("message", "Spotify connected successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Fetch the connected user's Spotify profile
    @GetMapping("/me")
    public ResponseEntity<?> getSpotifyProfile(Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            // We'll flesh this out more when we build the frontend
            return ResponseEntity.ok(Map.of("message", "Profile endpoint ready"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}