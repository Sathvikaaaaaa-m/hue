package com.hue.huepro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BoardTrackRequest {

    // Spotify track ids are 22 base-62 characters
    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]{22}$", message = "Invalid Spotify track id")
    private String spotifyTrackId;

    @NotBlank
    @Size(max = 500)
    private String title;

    @NotBlank
    @Size(max = 500)
    private String artist;

    @Size(max = 1000)
    @Pattern(
    regexp = "^https://i\\.scdn\\.co/[^\\s]+$",
    message = "Album art must come from Spotify"
)
    private String albumArtUrl;
}