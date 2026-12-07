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
public class PostResponse {
    private UUID id;
    private String caption;
    private String imageUrl;
    private int width;
    private int height;
    private String color;
    private String username;
    private LocalDateTime createdAt;
}