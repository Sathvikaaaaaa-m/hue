package com.hue.huepro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardImageResponse {
    private UUID id;
    private String externalId;
    private String imageUrl;
    private String thumbUrl;
    private String altText;
    private String source;
    private Float width;
    private Float height;
}