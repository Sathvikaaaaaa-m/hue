package com.hue.huepro.repository;

import com.hue.huepro.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LikeRepository extends JpaRepository<Like, UUID> {
    Optional<Like> findByUserIdAndBoardId(UUID userId, UUID boardId);
    long countByBoardId(UUID boardId);
    boolean existsByUserIdAndBoardId(UUID userId, UUID boardId);
}