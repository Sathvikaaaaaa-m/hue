package com.hue.huepro.controller;

import com.hue.huepro.dto.request.BoardTrackRequest;
import com.hue.huepro.dto.response.BoardTrackResponse;
import com.hue.huepro.service.BoardTrackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/boards/{boardId}/tracks")
public class BoardTrackController {

    private final BoardTrackService boardTrackService;

    public BoardTrackController(BoardTrackService boardTrackService) {
        this.boardTrackService = boardTrackService;
    }

    @GetMapping
    public List<BoardTrackResponse> getTracks(@PathVariable UUID boardId, Authentication authentication) {
        return boardTrackService.getTracks(boardId, userId(authentication));
    }

    @PostMapping
    public ResponseEntity<BoardTrackResponse> addTrack(@PathVariable UUID boardId,
                                                       @Valid @RequestBody BoardTrackRequest request,
                                                       Authentication authentication) {
        BoardTrackResponse track = boardTrackService.addTrack(boardId, request, userId(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(track);
    }

    @DeleteMapping("/{trackId}")
    public ResponseEntity<Void> removeTrack(@PathVariable UUID boardId,
                                            @PathVariable UUID trackId,
                                            Authentication authentication) {
        boardTrackService.removeTrack(boardId, trackId, userId(authentication));
        return ResponseEntity.noContent().build();
    }

    private UUID userId(Authentication authentication) {
        return (UUID) authentication.getPrincipal();
    }
}