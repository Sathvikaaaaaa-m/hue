package com.hue.huepro.controller;

import com.hue.huepro.dto.request.MoodApplyRequest;
import com.hue.huepro.dto.response.MoodResponse;
import com.hue.huepro.dto.response.MoodSuggestionResponse;
import com.hue.huepro.mood.Mood;
import com.hue.huepro.service.MoodService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
public class MoodController {

    private final MoodService moodService;

    public MoodController(MoodService moodService) {
        this.moodService = moodService;
    }

    @GetMapping("/api/moods")
    public List<MoodResponse> listMoods() {
        return moodService.listMoods();
    }

    @GetMapping("/api/boards/{boardId}/mood")
    public MoodSuggestionResponse suggest(@PathVariable UUID boardId, Authentication authentication) {
        return moodService.suggestForBoard(boardId, (UUID) authentication.getPrincipal());
    }

    @PutMapping("/api/boards/{boardId}/mood")
    public ResponseEntity<?> apply(@PathVariable UUID boardId,
                                   @Valid @RequestBody MoodApplyRequest request,
                                   Authentication authentication) {
        Optional<Mood> mood = Mood.fromKey(request.getMood());
        if (mood.isEmpty()) {
            return ResponseEntity.badRequest().body("Unknown mood");
        }
        return ResponseEntity.ok(
                moodService.applyMood(boardId, mood.get(), (UUID) authentication.getPrincipal()));
    }
}