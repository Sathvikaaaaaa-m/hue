package com.hue.huepro.service;

import com.hue.huepro.dto.request.BoardTrackRequest;
import com.hue.huepro.dto.response.BoardTrackResponse;
import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.BoardTrack;
import com.hue.huepro.exception.ConflictException;
import com.hue.huepro.exception.ResourceNotFoundException;
import com.hue.huepro.repository.BoardRepository;
import com.hue.huepro.repository.BoardTrackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BoardTrackService {

    private static final int MAX_TRACKS_PER_BOARD = 50;

    private final BoardTrackRepository boardTrackRepository;
    private final BoardRepository boardRepository;

    public BoardTrackService(BoardTrackRepository boardTrackRepository,
                             BoardRepository boardRepository) {
        this.boardTrackRepository = boardTrackRepository;
        this.boardRepository = boardRepository;
    }

    @Transactional(readOnly = true)
    public List<BoardTrackResponse> getTracks(UUID boardId, UUID requestingUserId) {
        Board board = findBoard(boardId);

        if (!board.isPublic() && !board.getUser().getId().equals(requestingUserId)) {
            throw new SecurityException("Access denied");
        }

        return boardTrackRepository.findByBoardIdOrderByCreatedAtAsc(boardId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BoardTrackResponse addTrack(UUID boardId, BoardTrackRequest request, UUID userId) {
        Board board = findBoard(boardId);
        requireOwner(board, userId);

        if (boardTrackRepository.existsByBoardIdAndSpotifyTrackId(boardId, request.getSpotifyTrackId())) {
            throw new ConflictException("Track is already on this board");
        }
        if (boardTrackRepository.countByBoardId(boardId) >= MAX_TRACKS_PER_BOARD) {
            throw new ConflictException("A board can hold up to " + MAX_TRACKS_PER_BOARD + " tracks");
        }

        BoardTrack track = BoardTrack.builder()
                .board(board)
                .spotifyTrackId(request.getSpotifyTrackId())
                .title(request.getTitle())
                .artist(request.getArtist())
                .albumArtUrl(request.getAlbumArtUrl())
                .build();

        return toResponse(boardTrackRepository.save(track));
    }

    @Transactional
    public void removeTrack(UUID boardId, UUID trackId, UUID userId) {
        Board board = findBoard(boardId);
        requireOwner(board, userId);

        BoardTrack track = boardTrackRepository.findById(trackId)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found"));

        // The track must belong to this board, not just any board the user owns
        if (!track.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("Track not found");
        }

        boardTrackRepository.delete(track);
    }

    private Board findBoard(UUID boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
    }

    private void requireOwner(Board board, UUID userId) {
        if (!board.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
    }

    private BoardTrackResponse toResponse(BoardTrack track) {
        return BoardTrackResponse.builder()
                .id(track.getId())
                .spotifyTrackId(track.getSpotifyTrackId())
                .title(track.getTitle())
                .artist(track.getArtist())
                .albumArtUrl(track.getAlbumArtUrl())
                .build();
    }
}