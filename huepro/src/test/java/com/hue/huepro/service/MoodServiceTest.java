package com.hue.huepro.service;

import com.hue.huepro.mood.Mood;
import com.hue.huepro.repository.BoardImageRepository;
import com.hue.huepro.repository.BoardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class MoodServiceTest {

    // fromColours is a pure function, so the repositories are never touched
    private final MoodService moodService =
            new MoodService(mock(BoardRepository.class), mock(BoardImageRepository.class));

    @ParameterizedTest(name = "#{0} -> {1}")
    @CsvSource({
            "3a0a0a, AGGRESSIVE",   // very dark, saturated red
            "0a1a3a, MELANCHOLIC",  // very dark blue
            "101010, DARK",         // near black, no hue
            "2e6b3a, PEACEFUL",     // forest green
            "ffb000, EUPHORIC",     // bright, saturated amber
            "e0e0e0, PEACEFUL",     // light grey, low saturation
            "707070, NOSTALGIC",    // mid grey
            "8ec5ff, DREAMY",       // light sky blue
            "1e4a8c, MELANCHOLIC",  // mid-dark blue
            "e8b4e8, ROMANTIC"      // light lavender
    })
    void singleColourMapsToExpectedMood(String hex, Mood expected) {
        assertEquals(expected, moodService.fromColours(List.of("#" + hex)));
    }

    @Test
    void hueIsAveragedAroundTheCircle() {
        // Hues 345 and 7 sit on either side of red. A plain average would give 176 (cyan).
        assertEquals(Mood.EUPHORIC, moodService.fromColours(List.of("#e6194b", "#e63219")));
    }

    @Test
    void emptyOrInvalidInputFallsBackToTheDefault() {
        assertEquals(Mood.DREAMY, moodService.fromColours(List.of()));
        assertEquals(Mood.DREAMY, moodService.fromColours(List.of("nope", "#12")));
    }

    @Test
    void moodKeysAreCaseInsensitive() {
        assertEquals(Optional.of(Mood.MELANCHOLIC), Mood.fromKey("melancholic"));
        assertTrue(Mood.fromKey("not-a-mood").isEmpty());
        assertTrue(Mood.fromKey(null).isEmpty());
    }
}