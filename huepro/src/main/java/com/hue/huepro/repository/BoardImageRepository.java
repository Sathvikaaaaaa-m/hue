package com.hue.huepro.repository;

import com.hue.huepro.entity.BoardImage;
import com.hue.huepro.entity.BoardImage.ImageSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface BoardImageRepository extends JpaRepository<BoardImage, UUID> {

    List<BoardImage> findByBoardIdOrderByCreatedAtAsc(UUID boardId);

    boolean existsByBoardIdAndExternalId(UUID boardId, String externalId);

    void deleteByBoardId(UUID boardId);

    void deleteByExternalIdAndSource(String externalId, ImageSource source);

    @Query("select i.board.id as boardId, count(i) as total from BoardImage i "
            + "where i.board.id in :boardIds group by i.board.id")
    List<BoardImageCount> countByBoardIds(@Param("boardIds") Collection<UUID> boardIds);

    // The oldest image of each board is its cover
    @Query("select i.board.id as boardId, i.thumbUrl as thumbUrl from BoardImage i "
            + "where i.board.id in :boardIds and i.createdAt = "
            + "(select min(f.createdAt) from BoardImage f where f.board.id = i.board.id)")
    List<BoardImageCover> findCovers(@Param("boardIds") Collection<UUID> boardIds);

    interface BoardImageCount {
        UUID getBoardId();
        long getTotal();
    }

    interface BoardImageCover {
        UUID getBoardId();
        String getThumbUrl();
    }
    long countByBoardId(UUID boardId);
}