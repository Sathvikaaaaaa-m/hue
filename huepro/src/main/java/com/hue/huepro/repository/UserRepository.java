package com.hue.huepro.repository;

import com.hue.huepro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findBySpotifyId(String spotifyId);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}