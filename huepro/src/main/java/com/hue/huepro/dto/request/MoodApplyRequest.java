package com.hue.huepro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MoodApplyRequest {

    @NotBlank
    @Size(max = 30)
    private String mood;
}