package com.hue.huepro.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "board_mood_tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardMoodTag {

    @EmbeddedId
    private BoardMoodTagId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("boardId")
    @JoinColumn(name = "board_id")
    private Board board;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("moodTagId")
    @JoinColumn(name = "mood_tag_id")
    private MoodTag moodTag;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BoardMoodTagId implements java.io.Serializable {
        @Column(name = "board_id")
        private java.util.UUID boardId;

        @Column(name = "mood_tag_id")
        private java.util.UUID moodTagId;
    }
}