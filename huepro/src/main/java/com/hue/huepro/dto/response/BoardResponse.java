package com.hue.huepro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardResponse {
    private UUID id;
    private String title;
    private String description;
    private String coverImageUrl;
    private String moodLabel;
    private Boolean isPublic;
    private UUID userId;
    private String username;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}