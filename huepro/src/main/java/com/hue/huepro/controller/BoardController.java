package com.hue.huepro.controller;

import com.hue.huepro.dto.request.BoardRequest;
import com.hue.huepro.dto.response.BoardResponse;
import com.hue.huepro.dto.response.PublicBoardResponse;
import com.hue.huepro.service.BoardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.hue.huepro.dto.response.PublicBoardResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @PostMapping
    public ResponseEntity<?> createBoard(@Valid @RequestBody BoardRequest request,
                                          Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            BoardResponse response = boardService.createBoard(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyBoards(Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            List<BoardResponse> boards = boardService.getUserBoards(userId);
            return ResponseEntity.ok(boards);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

   @GetMapping("/public")
    public ResponseEntity<List<PublicBoardResponse>> getPublicBoards(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "24") int size) {
    return ResponseEntity.ok(boardService.getPublicBoards(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBoardById(@PathVariable UUID id,
                                           Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            BoardResponse response = boardService.getBoardById(id, userId);
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBoard(@PathVariable UUID id,
                                          @Valid @RequestBody BoardRequest request,
                                          Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            BoardResponse response = boardService.updateBoard(id, request, userId);
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBoard(@PathVariable UUID id,
                                          Authentication authentication) {
        try {
            UUID userId = (UUID) authentication.getPrincipal();
            boardService.deleteBoard(id, userId);
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}