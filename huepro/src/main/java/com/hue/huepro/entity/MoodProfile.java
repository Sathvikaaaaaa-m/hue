package com.hue.huepro.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "mood_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoodProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

    // Stored as comma separated hex values e.g. "#1a1a2e,#16213e,#0f3460"
    @Column(name = "dominant_colours", length = 512)
    private String dominantColours;

    // Spotify audio feature values 0.0 to 1.0
    private Float energy;
    private Float valence;
    private Float tempo;
    private Float acousticness;
    private Float danceability;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}