package com.hue.huepro.controller;

import com.hue.huepro.dto.request.BoardImageRequest;
import com.hue.huepro.dto.response.BoardImageResponse;
import com.hue.huepro.service.BoardImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.hue.huepro.entity.BoardImage.ImageSource;
import com.hue.huepro.exception.BadRequestException;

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
    public List<BoardImageResponse> getImages(@PathVariable UUID boardId, Authentication authentication) {
        return boardImageService.getImages(boardId, userId(authentication));
    }

    @PostMapping
    public ResponseEntity<BoardImageResponse> addImage(
        @PathVariable UUID boardId,
        @Valid @RequestBody BoardImageRequest request,
        Authentication authentication) {

    if (request.getSource() != ImageSource.UNSPLASH) {
        throw new BadRequestException(
                "Community posts must be saved through the posts endpoint."
        );
    }

    BoardImageResponse image = boardImageService.addImage(
            boardId, request, userId(authentication)
    );

    return ResponseEntity.status(HttpStatus.CREATED).body(image);
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> removeImage(@PathVariable UUID boardId,
                                            @PathVariable UUID imageId,
                                            Authentication authentication) {
        boardImageService.removeImage(boardId, imageId, userId(authentication));
        return ResponseEntity.noContent().build();
    }

    private UUID userId(Authentication authentication) {
        return (UUID) authentication.getPrincipal();
    }
}