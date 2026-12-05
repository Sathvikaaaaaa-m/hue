package com.hue.huepro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoodSuggestionResponse {
    private MoodResponse mood;      // null when no pinned image has a colour yet
    private List<String> palette;   // distinct image colours, at most 6
    private int analysedImages;
}