package com.hue.huepro.controller;

import com.hue.huepro.service.MoodEngineService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/mood")
public class MoodEngineController {

    private final MoodEngineService moodEngineService;

    public MoodEngineController(MoodEngineService moodEngineService) {
        this.moodEngineService = moodEngineService;
    }

    // Flow 1 — Playlist to board images
    @GetMapping("/playlist-to-images")
    public ResponseEntity<?> playlistToImages(
            @RequestParam String playlistId,
            @RequestParam UUID boardId,
            Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            // In a real flow we'd fetch the user's stored Spotify token here
            // For now we accept it as a header for testing
            return ResponseEntity.ok(Map.of("message", "Flow 1 ready"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Flow 2 — Board colours to playlist
    @PostMapping("/colours-to-tracks")
    public ResponseEntity<?> coloursToTracks(
            @RequestParam UUID boardId,
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            String dominantColours = body.get("dominantColours");
            String accessToken = body.get("spotifyAccessToken");

            Map<String, Object> result = moodEngineService.generateTracksFromBoard(
                    accessToken, dominantColours, boardId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Utility — just get the mood label for a set of audio features
    @GetMapping("/label")
    public ResponseEntity<?> getMoodLabel(
            @RequestParam float energy,
            @RequestParam float valence,
            @RequestParam float acousticness) {
        String label = moodEngineService.mapFeaturesToMood(energy, valence, acousticness);
        return ResponseEntity.ok(Map.of("moodLabel", label));
    }
}