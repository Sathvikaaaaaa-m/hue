package com.hue.huepro.repository;

import com.hue.huepro.entity.Board;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

@Repository
public interface BoardRepository extends JpaRepository<Board, UUID> {

    List<Board> findByUserId(UUID userId);

    // join fetch loads each owner in the same query, so Explore never lazy-loads users one by one
    @Query("select b from Board b join fetch b.user where b.isPublic = true order by b.createdAt desc")
    List<Board> findPublicWithOwner(Pageable pageable);

    @Modifying
    @Query("delete from BoardMoodTag t where t.board.id = :boardId")
    void deleteMoodTags(@Param("boardId") UUID boardId);

    @Modifying
    @Query("delete from MoodProfile m where m.board.id = :boardId")
    void deleteMoodProfile(@Param("boardId") UUID boardId);

    @Modifying
    @Query("delete from Like l where l.board.id = :boardId")
    void deleteLikes(@Param("boardId") UUID boardId);
}