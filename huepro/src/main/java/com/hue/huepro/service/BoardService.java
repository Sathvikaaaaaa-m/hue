package com.hue.huepro.service;

import com.hue.huepro.dto.request.BoardRequest;
import com.hue.huepro.dto.response.BoardResponse;
import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.User;
import com.hue.huepro.repository.BoardRepository;
import com.hue.huepro.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import com.hue.huepro.repository.BoardImageRepository;
import org.springframework.transaction.annotation.Transactional;
import com.hue.huepro.dto.response.PublicBoardResponse;
import org.springframework.data.domain.PageRequest;
import com.hue.huepro.repository.BoardTrackRepository;

@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final BoardImageRepository boardImageRepository;
    private final BoardTrackRepository boardTrackRepository;
    public BoardService(BoardRepository boardRepository,
                    UserRepository userRepository,
                    BoardImageRepository boardImageRepository,
                    BoardTrackRepository boardTrackRepository) {
    this.boardRepository = boardRepository;
    this.userRepository = userRepository;
    this.boardImageRepository = boardImageRepository;
    this.boardTrackRepository = boardTrackRepository;
}

    public BoardResponse createBoard(BoardRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Board board = Board.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .coverImageUrl(request.getCoverImageUrl())
                .moodLabel(request.getMoodLabel())
                .isPublic(Boolean.TRUE.equals(request.getIsPublic()))
                .build();

        Board saved = boardRepository.save(board);
        return toResponse(saved);
    }

    public List<BoardResponse> getUserBoards(UUID userId) {
        return boardRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public BoardResponse getBoardById(UUID boardId, UUID requestingUserId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("Board not found"));

        if (!board.isPublic() && !board.getUser().getId().equals(requestingUserId)) {
            throw new SecurityException("Access denied");
        }

        return toResponse(board);
    }

    @Transactional(readOnly = true)
public List<PublicBoardResponse> getPublicBoards(int page, int size) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), 50);

    return boardRepository
            .findByIsPublicTrueOrderByCreatedAtDesc(PageRequest.of(safePage, safeSize))
            .stream()
            .map(this::toPublicResponse)
            .toList();
}

private PublicBoardResponse toPublicResponse(Board board) {
    String cover = board.getCoverImageUrl();
    if (cover == null || cover.isBlank()) {
        cover = boardImageRepository
                .findFirstByBoardIdOrderByCreatedAtAsc(board.getId())
                .map(image -> image.getThumbUrl())
                .orElse(null);
    }

    return PublicBoardResponse.builder()
            .id(board.getId())
            .title(board.getTitle())
            .description(board.getDescription())
            .moodLabel(board.getMoodLabel())
            .coverImageUrl(cover)
            .imageCount(boardImageRepository.countByBoardId(board.getId()))
            .username(board.getUser().getUsername())
            .createdAt(board.getCreatedAt())
            .build();
}

    public BoardResponse updateBoard(UUID boardId, BoardRequest request, UUID userId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("Board not found"));

        if (!board.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        board.setTitle(request.getTitle());
        board.setDescription(request.getDescription());
        board.setCoverImageUrl(request.getCoverImageUrl());
        board.setMoodLabel(request.getMoodLabel());
        board.setPublic(Boolean.TRUE.equals(request.getIsPublic()));

        return toResponse(boardRepository.save(board));
    }

    @Transactional
    public void deleteBoard(UUID boardId, UUID userId) {
    Board board = boardRepository.findById(boardId)
            .orElseThrow(() -> new IllegalArgumentException("Board not found"));

    if (!board.getUser().getId().equals(userId)) {
        throw new SecurityException("Access denied");
    }

    boardImageRepository.deleteByBoardId(boardId);
    boardTrackRepository.deleteByBoardId(boardId);
    boardRepository.delete(board);
    }

    private BoardResponse toResponse(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .title(board.getTitle())
                .description(board.getDescription())
                .coverImageUrl(board.getCoverImageUrl())
                .moodLabel(board.getMoodLabel())
                .isPublic(board.isPublic())
                .userId(board.getUser().getId())
                .username(board.getUser().getUsername())
                .createdAt(board.getCreatedAt())
                .updatedAt(board.getUpdatedAt())
                .build();
    }
}