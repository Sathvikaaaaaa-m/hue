package com.hue.huepro.service;

import com.hue.huepro.dto.response.MoodResponse;
import com.hue.huepro.dto.response.MoodSuggestionResponse;
import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.BoardImage;
import com.hue.huepro.exception.ResourceNotFoundException;
import com.hue.huepro.mood.Mood;
import com.hue.huepro.repository.BoardImageRepository;
import com.hue.huepro.repository.BoardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class MoodService {

    private static final Pattern HEX = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final int MAX_PALETTE = 6;

    private final BoardRepository boardRepository;
    private final BoardImageRepository boardImageRepository;

    public MoodService(BoardRepository boardRepository,
                       BoardImageRepository boardImageRepository) {
        this.boardRepository = boardRepository;
        this.boardImageRepository = boardImageRepository;
    }

    public List<MoodResponse> listMoods() {
        return Arrays.stream(Mood.values()).map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MoodSuggestionResponse suggestForBoard(UUID boardId, UUID requestingUserId) {
        Board board = findBoard(boardId);

        if (!board.isPublic() && !board.getUser().getId().equals(requestingUserId)) {
            throw new SecurityException("Access denied");
        }

        List<String> colours = boardImageRepository.findByBoardIdOrderByCreatedAtAsc(boardId)
                .stream()
                .map(BoardImage::getColor)
                .filter(c -> c != null && HEX.matcher(c).matches())
                .toList();

        Mood mood = colours.isEmpty() ? null : fromColours(colours);

        return MoodSuggestionResponse.builder()
                .mood(mood == null ? null : toResponse(mood))
                .palette(colours.stream().distinct().limit(MAX_PALETTE).toList())
                .analysedImages(colours.size())
                .build();
    }

    @Transactional
    public MoodResponse applyMood(UUID boardId, Mood mood, UUID userId) {
        Board board = findBoard(boardId);

        if (!board.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        board.setMoodLabel(mood.getLabel());
        boardRepository.save(board);
        return toResponse(mood);
    }

    // Pure function: easy to unit test. Colours -> average HSL -> mood.
    public Mood fromColours(List<String> hexColours) {
        double sumLightness = 0;
        double sumSaturation = 0;
        double x = 0;
        double y = 0;
        int count = 0;

        for (String hex : hexColours) {
            double[] hsl = toHsl(hex);
            if (hsl == null) continue;

            sumSaturation += hsl[1];
            sumLightness += hsl[2];

            // Hue is an angle, so average it on the circle, weighted by saturation
            double radians = Math.toRadians(hsl[0]);
            x += Math.cos(radians) * hsl[1];
            y += Math.sin(radians) * hsl[1];
            count++;
        }

        if (count == 0) return Mood.DREAMY; // nothing usable, neutral default

        double hue = (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
        return classify(hue, sumSaturation / count, sumLightness / count);
    }

    private Mood classify(double hue, double saturation, double lightness) {
        boolean warm = hue < 70 || hue >= 330;    // reds, oranges, yellows, pinks
        boolean green = hue >= 70 && hue < 170;
        boolean cool = hue >= 170 && hue < 260;   // cyans and blues
        // anything else is purple or magenta (260 to 330)

        if (lightness < 0.28) {
            if (warm && saturation > 0.3) return Mood.AGGRESSIVE;
            if (cool) return Mood.MELANCHOLIC;
            return Mood.DARK;
        }
        if (saturation < 0.2) {
            return lightness > 0.6 ? Mood.PEACEFUL : Mood.NOSTALGIC;
        }
        if (warm) return saturation > 0.5 ? Mood.EUPHORIC : Mood.NOSTALGIC;
        if (green) return Mood.PEACEFUL;
        if (cool) return lightness > 0.5 ? Mood.DREAMY : Mood.MELANCHOLIC;
        return lightness > 0.5 ? Mood.ROMANTIC : Mood.DREAMY;
    }

    // Returns {hue 0-360, saturation 0-1, lightness 0-1}, or null for an invalid colour
    private static double[] toHsl(String hex) {
        if (hex == null || !HEX.matcher(hex).matches()) return null;

        double r = Integer.parseInt(hex.substring(1, 3), 16) / 255.0;
        double g = Integer.parseInt(hex.substring(3, 5), 16) / 255.0;
        double b = Integer.parseInt(hex.substring(5, 7), 16) / 255.0;

        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double lightness = (max + min) / 2;
        double delta = max - min;

        double hue = 0;
        double saturation = 0;

        if (delta > 0) {
            saturation = delta / (1 - Math.abs(2 * lightness - 1));
            if (max == r) hue = ((g - b) / delta) % 6;
            else if (max == g) hue = (b - r) / delta + 2;
            else hue = (r - g) / delta + 4;
            hue *= 60;
            if (hue < 0) hue += 360;
        }

        return new double[]{hue, saturation, lightness};
    }

    private Board findBoard(UUID boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
    }

    private MoodResponse toResponse(Mood mood) {
        return MoodResponse.builder()
                .key(mood.name())
                .label(mood.getLabel())
                .imageQueries(mood.getImageQueries())
                .musicQueries(mood.getMusicQueries())
                .build();
    }
}