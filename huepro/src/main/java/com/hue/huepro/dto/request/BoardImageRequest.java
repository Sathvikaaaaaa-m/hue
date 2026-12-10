package com.hue.huepro.dto.request;

import com.hue.huepro.entity.BoardImage.ImageSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BoardImageRequest {

    @NotBlank
    @Size(max = 100)
    private String externalId;

    @NotBlank
    @Size(max = 1000)
    @Pattern(
    regexp = "^https://images\\.unsplash\\.com/[^\\s]+$",
    message = "Image URL must come from Unsplash"
)
    private String imageUrl;

    @NotBlank
    @Size(max = 1000)
    @Pattern(
    regexp = "^https://images\\.unsplash\\.com/[^\\s]+$",
    message = "Image URL must come from Unsplash"
)
    private String thumbUrl;

    @Size(max = 500)
    private String altText;

    @NotNull
    private ImageSource source;

    @Positive
    private Float width;

    @Positive
    private Float height;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Colour must be a hex value like #A1B2C3")
    private String color;
}