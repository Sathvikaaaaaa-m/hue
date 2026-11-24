package com.hue.huepro.controller;

import com.hue.huepro.dto.request.BoardImageRequest;
import com.hue.huepro.dto.response.BoardImageResponse;
import com.hue.huepro.service.BoardImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/boards/{boardId}/images")
public class BoardImageController {

    private final BoardImageService boardImageService;

    public BoardImageController(BoardImageService boardImageService) {
        this.boardImageService = boardImageService;
    }

    @GetMapping
    public ResponseEntity<?> getImages(@PathVariable UUID boardId, Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            List<BoardImageResponse> images = boardImageService.getImages(boardId, userId);
            return ResponseEntity.ok(images);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> addImage(@PathVariable UUID boardId,
                                      @Valid @RequestBody BoardImageRequest request,
                                      Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            BoardImageResponse image = boardImageService.addImage(boardId, request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(image);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> removeImage(@PathVariable UUID boardId,
                                         @PathVariable UUID imageId,
                                         Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            boardImageService.removeImage(boardId, imageId, userId);
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}