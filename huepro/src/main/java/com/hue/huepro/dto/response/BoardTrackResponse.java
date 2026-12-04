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
public class BoardTrackResponse {
    private UUID id;
    private String spotifyTrackId;
    private String title;
    private String artist;
    private String albumArtUrl;
}