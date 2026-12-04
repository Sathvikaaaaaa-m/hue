package com.hue.huepro.repository;

import com.hue.huepro.entity.BoardTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface BoardTrackRepository extends JpaRepository<BoardTrack, UUID> {
    List<BoardTrack> findByBoardIdOrderByCreatedAtAsc(UUID boardId);
    boolean existsByBoardIdAndSpotifyTrackId(UUID boardId, String spotifyTrackId);
    long countByBoardId(UUID boardId);
    void deleteByBoardId(UUID boardId);
}