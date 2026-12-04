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
    public ResponseEntity<?> getTracks(@PathVariable UUID boardId, Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            List<BoardTrackResponse> tracks = boardTrackService.getTracks(boardId, userId);
            return ResponseEntity.ok(tracks);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> addTrack(@PathVariable UUID boardId,
                                      @Valid @RequestBody BoardTrackRequest request,
                                      Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            BoardTrackResponse track = boardTrackService.addTrack(boardId, request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(track);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{trackId}")
    public ResponseEntity<?> removeTrack(@PathVariable UUID boardId,
                                         @PathVariable UUID trackId,
                                         Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            boardTrackService.removeTrack(boardId, trackId, userId);
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}