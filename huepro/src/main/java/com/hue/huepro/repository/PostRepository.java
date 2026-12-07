package com.hue.huepro.repository;

import com.hue.huepro.entity.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    // join fetch loads each author in the same query, so the feed has no N+1
    @Query("select p from Post p join fetch p.author order by p.createdAt desc")
    List<Post> findFeed(Pageable pageable);

    long countByAuthorIdAndCreatedAtAfter(UUID authorId, LocalDateTime since);
}