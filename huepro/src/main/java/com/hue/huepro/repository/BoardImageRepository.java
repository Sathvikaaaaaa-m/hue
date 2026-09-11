package com.hue.huepro.repository;

import com.hue.huepro.entity.BoardImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface BoardImageRepository extends JpaRepository<BoardImage, UUID> {
    List<BoardImage> findByBoardId(UUID boardId);
    void deleteByBoardId(UUID boardId);
}