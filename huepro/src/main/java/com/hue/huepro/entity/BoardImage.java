package com.hue.huepro.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "board_images",
    uniqueConstraints = @UniqueConstraint(columnNames = {"board_id", "external_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardImage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

    // The provider's own id (e.g. the Unsplash photo id). Prevents pinning the same image twice.
    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(name = "image_url", nullable = false, length = 1000)
    private String imageUrl;

    @Column(name = "thumb_url", nullable = false, length = 1000)
    private String thumbUrl;

    @Column(name = "alt_text", length = 500)
    private String altText;
    // Dominant colour reported by Unsplash, used by the mood engine
    @Column(length = 7)
    private String color;

    @Column(name = "cloudinary_id")
    private String cloudinaryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImageSource source;

    @Column(name = "pos_x")
    private Float posX;

    @Column(name = "pos_y")
    private Float posY;

    private Float width;
    private Float height;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum ImageSource {
        UNSPLASH, UPLOAD
    }
}