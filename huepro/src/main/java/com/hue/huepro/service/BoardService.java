package com.hue.huepro.service;

import com.hue.huepro.dto.request.BoardRequest;
import com.hue.huepro.dto.response.BoardResponse;
import com.hue.huepro.dto.response.PublicBoardResponse;
import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.User;
import com.hue.huepro.exception.ResourceNotFoundException;
import com.hue.huepro.repository.BoardImageRepository;
import com.hue.huepro.repository.BoardRepository;
import com.hue.huepro.repository.BoardTrackRepository;
import com.hue.huepro.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

    @Transactional
    public BoardResponse createBoard(BoardRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Board board = Board.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .coverImageUrl(request.getCoverImageUrl())
                .moodLabel(request.getMoodLabel())
                .isPublic(Boolean.TRUE.equals(request.getIsPublic()))
                .build();

        return toResponse(boardRepository.save(board));
    }

    @Transactional(readOnly = true)
    public List<BoardResponse> getUserBoards(UUID userId) {
        return boardRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BoardResponse getBoardById(UUID boardId, UUID requestingUserId) {
        Board board = findBoard(boardId);

        if (!board.isPublic() && !board.getUser().getId().equals(requestingUserId)) {
            throw new SecurityException("Access denied");
        }

        return toResponse(board);
    }

    // Three queries per page no matter how many boards: boards (with owner), image counts, covers
    @Transactional(readOnly = true)
    public List<PublicBoardResponse> getPublicBoards(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        List<Board> boards = boardRepository.findPublicWithOwner(PageRequest.of(safePage, safeSize));
        if (boards.isEmpty()) {
            return List.of();
        }

        List<UUID> ids = boards.stream().map(Board::getId).toList();

        Map<UUID, Long> counts = new HashMap<>();
        boardImageRepository.countByBoardIds(ids)
                .forEach(row -> counts.put(row.getBoardId(), row.getTotal()));

        Map<UUID, String> covers = new HashMap<>();
        boardImageRepository.findCovers(ids)
                .forEach(row -> covers.putIfAbsent(row.getBoardId(), row.getThumbUrl()));

        return boards.stream()
                .map(board -> toPublicResponse(
                        board,
                        counts.getOrDefault(board.getId(), 0L),
                        covers.get(board.getId())))
                .toList();
    }

    @Transactional
    public BoardResponse updateBoard(UUID boardId, BoardRequest request, UUID userId) {
        Board board = findBoard(boardId);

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
    Board board = findBoard(boardId);

    if (!board.getUser().getId().equals(userId)) {
        throw new SecurityException("Access denied");
    }

    boardRepository.deleteMoodTags(boardId);
    boardRepository.deleteMoodProfile(boardId);
    boardRepository.deleteLikes(boardId);

    boardImageRepository.deleteByBoardId(boardId);
    boardTrackRepository.deleteByBoardId(boardId);

    boardRepository.delete(board);
    }

    private Board findBoard(UUID boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
    }

    private BoardResponse toResponse(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .title(board.getTitle())
                .description(board.getDescription())
                .coverImageUrl(board.getCoverImageUrl())
                .moodLabel(board.getMoodLabel())
                .isPublic(board.isPublic())
                .username(board.getUser().getUsername())
                .createdAt(board.getCreatedAt())
                .updatedAt(board.getUpdatedAt())
                .build();
    }

    private PublicBoardResponse toPublicResponse(Board board, long imageCount, String firstImageThumb) {
        String cover = board.getCoverImageUrl();
        if (cover == null || cover.isBlank()) {
            cover = firstImageThumb;
        }

        return PublicBoardResponse.builder()
                .id(board.getId())
                .title(board.getTitle())
                .description(board.getDescription())
                .moodLabel(board.getMoodLabel())
                .coverImageUrl(cover)
                .imageCount(imageCount)
                .username(board.getUser().getUsername())
                .createdAt(board.getCreatedAt())
                .build();
    }
}