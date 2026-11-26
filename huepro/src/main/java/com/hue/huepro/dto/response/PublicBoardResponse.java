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
public class PublicBoardResponse {
    private UUID id;
    private String title;
    private String description;
    private String moodLabel;
    private String coverImageUrl;
    private long imageCount;
    private String username;
    private LocalDateTime createdAt;
}