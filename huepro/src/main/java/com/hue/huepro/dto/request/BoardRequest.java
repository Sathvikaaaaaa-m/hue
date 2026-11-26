package com.hue.huepro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BoardRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be under 100 characters")
    private String title;

    @Size(max = 500, message = "Description must be under 500 characters")
    private String description;

    @Size(max = 1000)
    private String coverImageUrl;

    @Size(max = 50)
    private String moodLabel;

    // Boolean (not boolean) so the JSON property is exactly "isPublic"
    private Boolean isPublic;
}