package com.hue.huepro.service;

import com.hue.huepro.dto.request.BoardImageRequest;
import com.hue.huepro.dto.response.BoardImageResponse;
import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.BoardImage;
import com.hue.huepro.entity.BoardImage.ImageSource;
import com.hue.huepro.entity.User;
import com.hue.huepro.repository.BoardImageRepository;
import com.hue.huepro.repository.BoardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.hue.huepro.exception.ConflictException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoardImageServiceTest {

    @Mock
    private BoardImageRepository boardImageRepository;

    @Mock
    private BoardRepository boardRepository;

    @InjectMocks
    private BoardImageService service;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID strangerId = UUID.randomUUID();
    private final UUID boardId = UUID.randomUUID();

    private Board board;

    @BeforeEach
    void setUp() {
        User owner = User.builder().id(ownerId).username("owner").build();
        board = Board.builder().id(boardId).user(owner).title("Mine").isPublic(false).build();
    }

    private BoardImageRequest request(String externalId) {
        BoardImageRequest request = new BoardImageRequest();
        request.setExternalId(externalId);
        request.setImageUrl("https://images.example.com/full.jpg");
        request.setThumbUrl("https://images.example.com/thumb.jpg");
        request.setSource(ImageSource.UNSPLASH);
        return request;
    }

    @Test
    void ownerCanPinAnImage() {
        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));
        when(boardImageRepository.existsByBoardIdAndExternalId(boardId, "abc")).thenReturn(false);
        when(boardImageRepository.save(any(BoardImage.class))).thenAnswer(inv -> inv.getArgument(0));

        BoardImageResponse response = service.addImage(boardId, request("abc"), ownerId);

        assertEquals("abc", response.getExternalId());
        verify(boardImageRepository).save(any(BoardImage.class));
    }

    @Test
    void strangerCannotPinAnImage() {
        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));

        assertThrows(SecurityException.class,
                () -> service.addImage(boardId, request("abc"), strangerId));

        verify(boardImageRepository, never()).save(any(BoardImage.class));
    }

    @Test
    void pinningTheSameImageTwiceIsRejected() {
        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));
        when(boardImageRepository.existsByBoardIdAndExternalId(boardId, "abc")).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> service.addImage(boardId, request("abc"), ownerId));

        verify(boardImageRepository, never()).save(any(BoardImage.class));
    }

    @Test
    void cannotRemoveAnImageThatBelongsToAnotherBoard() {
        // The caller owns this board, but the image lives on a different one (the IDOR case)
        Board otherBoard = Board.builder().id(UUID.randomUUID()).user(board.getUser()).build();
        UUID imageId = UUID.randomUUID();
        BoardImage foreignImage = BoardImage.builder().id(imageId).board(otherBoard).build();

        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));
        when(boardImageRepository.findById(imageId)).thenReturn(Optional.of(foreignImage));

        assertThrows(IllegalArgumentException.class,
                () -> service.removeImage(boardId, imageId, ownerId));

        verify(boardImageRepository, never()).delete(any(BoardImage.class));
    }

    @Test
    void strangerCannotReadAPrivateBoard() {
        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));

        assertThrows(SecurityException.class, () -> service.getImages(boardId, strangerId));
    }

    @Test
    void anyoneCanReadAPublicBoard() {
        board.setPublic(true);
        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));
        when(boardImageRepository.findByBoardIdOrderByCreatedAtAsc(boardId)).thenReturn(List.of());

        assertTrue(service.getImages(boardId, strangerId).isEmpty());
    }
    @Test
    void cannotExceedBoardImageLimit() {
    when(boardRepository.findById(boardId))
            .thenReturn(Optional.of(board));

    when(boardImageRepository.countByBoardId(boardId))
            .thenReturn(100L);

    assertThrows(ConflictException.class,
            () -> service.addImage(
                    boardId, request("new-image"), ownerId
            ));

    verify(boardImageRepository, never())
            .save(any(BoardImage.class));
    }
}