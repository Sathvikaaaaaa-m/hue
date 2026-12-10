package com.hue.huepro.service;

import com.hue.huepro.dto.request.BoardImageRequest;
import com.hue.huepro.dto.response.BoardImageResponse;
import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.BoardImage;
import com.hue.huepro.exception.ConflictException;
import com.hue.huepro.exception.ResourceNotFoundException;
import com.hue.huepro.repository.BoardImageRepository;
import com.hue.huepro.repository.BoardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BoardImageService {
    private static final int MAX_IMAGES_PER_BOARD = 100;
    private final BoardImageRepository boardImageRepository;
    private final BoardRepository boardRepository;

    public BoardImageService(BoardImageRepository boardImageRepository,
                             BoardRepository boardRepository) {
        this.boardImageRepository = boardImageRepository;
        this.boardRepository = boardRepository;
    }

    @Transactional(readOnly = true)
    public List<BoardImageResponse> getImages(UUID boardId, UUID requestingUserId) {
        Board board = findBoard(boardId);

        if (!board.isPublic() && !board.getUser().getId().equals(requestingUserId)) {
            throw new SecurityException("Access denied");
        }

        return boardImageRepository.findByBoardIdOrderByCreatedAtAsc(boardId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BoardImageResponse addImage(UUID boardId, BoardImageRequest request, UUID userId) {
        Board board = findBoard(boardId);
        requireOwner(board, userId);
        if (boardImageRepository.countByBoardId(boardId)>= MAX_IMAGES_PER_BOARD) 
        {
            throw new ConflictException(
            "A board can hold up to "+ MAX_IMAGES_PER_BOARD + " images"
        );
        }
        if (boardImageRepository.existsByBoardIdAndExternalId(boardId, request.getExternalId())) {
            throw new ConflictException("Image is already on this board");
        }

        BoardImage image = BoardImage.builder()
                .board(board)
                .externalId(request.getExternalId())
                .imageUrl(request.getImageUrl())
                .thumbUrl(request.getThumbUrl())
                .altText(request.getAltText())
                .color(request.getColor())
                .source(request.getSource())
                .width(request.getWidth())
                .height(request.getHeight())
                .build();

        return toResponse(boardImageRepository.save(image));
    }

    @Transactional
    public void removeImage(UUID boardId, UUID imageId, UUID userId) {
        Board board = findBoard(boardId);
        requireOwner(board, userId);

        BoardImage image = boardImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found"));

        // The image must belong to this board, not just any board the user owns
        if (!image.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("Image not found");
        }

        boardImageRepository.delete(image);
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

    private BoardImageResponse toResponse(BoardImage image) {
        return BoardImageResponse.builder()
                .id(image.getId())
                .externalId(image.getExternalId())
                .imageUrl(image.getImageUrl())
                .thumbUrl(image.getThumbUrl())
                .altText(image.getAltText())
                .source(image.getSource().name())
                .width(image.getWidth())
                .height(image.getHeight())
                .build();
    }
}