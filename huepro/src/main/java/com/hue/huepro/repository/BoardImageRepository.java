package com.hue.huepro.repository;

import com.hue.huepro.entity.BoardImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface BoardImageRepository extends JpaRepository<BoardImage, UUID> {
    List<BoardImage> findByBoardIdOrderByCreatedAtAsc(UUID boardId);
    boolean existsByBoardIdAndExternalId(UUID boardId, String externalId);
    void deleteByBoardId(UUID boardId);
}