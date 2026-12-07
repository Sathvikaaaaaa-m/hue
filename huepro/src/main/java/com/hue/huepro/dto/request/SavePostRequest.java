package com.hue.huepro.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class SavePostRequest {

    @NotNull
    private UUID boardId;
}