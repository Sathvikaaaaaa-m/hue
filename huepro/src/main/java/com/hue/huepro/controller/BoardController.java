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
    public ResponseEntity<BoardResponse> createBoard(@Valid @RequestBody BoardRequest request,
                                                     Authentication authentication) {
        BoardResponse response = boardService.createBoard(request, userId(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    public List<BoardResponse> getMyBoards(Authentication authentication) {
        return boardService.getUserBoards(userId(authentication));
    }

    @GetMapping("/public")
    public List<PublicBoardResponse> getPublicBoards(@RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "24") int size) {
        return boardService.getPublicBoards(page, size);
    }

    @GetMapping("/{id}")
    public BoardResponse getBoardById(@PathVariable UUID id, Authentication authentication) {
        return boardService.getBoardById(id, userId(authentication));
    }

    @PutMapping("/{id}")
    public BoardResponse updateBoard(@PathVariable UUID id,
                                     @Valid @RequestBody BoardRequest request,
                                     Authentication authentication) {
        return boardService.updateBoard(id, request, userId(authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable UUID id, Authentication authentication) {
        boardService.deleteBoard(id, userId(authentication));
        return ResponseEntity.noContent().build();
    }

    // The id comes from the verified token, never from the request
    private UUID userId(Authentication authentication) {
        return (UUID) authentication.getPrincipal();
    }
}