package com.hue.huepro.repository;

import com.hue.huepro.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface BoardRepository extends JpaRepository<Board, UUID> {
    List<Board> findByUserId(UUID userId);
    List<Board> findByIsPublicTrue();
    List<Board> findByUserIdAndIsPublicTrue(UUID userId);
}