package com.hue.huepro.service;

import com.hue.huepro.entity.Board;
import com.hue.huepro.entity.MoodProfile;
import com.hue.huepro.repository.BoardRepository;
import com.hue.huepro.repository.MoodProfileRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MoodEngineService {

    private final MoodProfileRepository moodProfileRepository;
    private final BoardRepository boardRepository;
    private final SpotifyService spotifyService;
    private final UnsplashService unsplashService;

    public MoodEngineService(MoodProfileRepository moodProfileRepository,
                              BoardRepository boardRepository,
                              SpotifyService spotifyService,
                              UnsplashService unsplashService) {
        this.moodProfileRepository = moodProfileRepository;
        this.boardRepository = boardRepository;
        this.spotifyService = spotifyService;
        this.unsplashService = unsplashService;
    }

    // Flow 1 — Given a Spotify playlist's audio features, generate image search queries
    public Map<String, Object> generateImagesFromPlaylist(String accessToken,
                                                           String playlistId,
                                                           UUID boardId) {
        // Fetch playlist tracks from Spotify
        Map<String, Object> playlistData = spotifyService.getPlaylistTracks(accessToken, playlistId);

        // Extract audio features and compute averages
        float[] features = spotifyService.getAverageAudioFeatures(accessToken, playlistId);
        float energy = features[0];
        float valence = features[1];
        float tempo = features[2];
        float acousticness = features[3];

        // Map audio features to a mood label
        String moodLabel = mapFeaturesToMood(energy, valence, acousticness);

        // Map mood to Unsplash search query
        String imageQuery = mapMoodToImageQuery(moodLabel);

        // Map mood to a colour for colour-filtered search
        String colour = mapMoodToColour(energy, valence);

        // Search Unsplash with mood-derived query and colour
        Map<String, Object> images = unsplashService.searchImagesByColour(imageQuery, colour, 1);

        // Save mood profile to the board
        saveMoodProfile(boardId, energy, valence, tempo, acousticness, colour, moodLabel);

        return images;
    }

    // Flow 2 — Given colours from a board, suggest Spotify tracks
    public Map<String, Object> generateTracksFromBoard(String accessToken,
                                                        String dominantColours,
                                                        UUID boardId) {
        // Map colours to audio feature targets
        float[] targets = mapColoursToAudioFeatures(dominantColours);
        float targetEnergy = targets[0];
        float targetValence = targets[1];

        // Get Spotify recommendations based on audio feature targets
        Map<String, Object> recommendations = spotifyService.getRecommendations(
                accessToken, targetEnergy, targetValence);

        // Derive mood label from the colour
        String moodLabel = mapFeaturesToMood(targetEnergy, targetValence, 0.5f);

        // Save mood profile
        saveMoodProfile(boardId, targetEnergy, targetValence, 120f, 0.5f, dominantColours, moodLabel);

        return recommendations;
    }

    // Maps Spotify audio features to a human-readable mood label
    public String mapFeaturesToMood(float energy, float valence, float acousticness) {
        if (energy > 0.7f && valence > 0.6f) return "euphoric";
        if (energy > 0.7f && valence < 0.4f) return "aggressive";
        if (energy < 0.4f && valence > 0.6f) return "peaceful";
        if (energy < 0.4f && valence < 0.4f) return "melancholic";
        if (acousticness > 0.7f) return "acoustic";
        if (energy > 0.5f && valence > 0.5f) return "upbeat";
        return "chill";
    }

    // Maps a mood label to a good Unsplash search query
    private String mapMoodToImageQuery(String mood) {
        return switch (mood) {
            case "euphoric" -> "vibrant colorful festival lights";
            case "aggressive" -> "dark stormy dramatic urban";
            case "peaceful" -> "soft nature morning light";
            case "melancholic" -> "rainy window alone fog city";
            case "acoustic" -> "warm coffee cozy wood";
            case "upbeat" -> "bright summer energy color";
            default -> "aesthetic calm minimal";
        };
    }

    // Maps mood to an Unsplash colour filter
    private String mapMoodToColour(float energy, float valence) {
        if (energy > 0.7f && valence > 0.6f) return "yellow";
        if (energy > 0.7f && valence < 0.4f) return "black";
        if (energy < 0.4f && valence > 0.6f) return "green";
        if (energy < 0.4f && valence < 0.4f) return "blue";
        return "white";
    }

    // Maps dominant hex colours from a board to Spotify audio feature targets
    private float[] mapColoursToAudioFeatures(String dominantColours) {
        float energy = 0.5f;
        float valence = 0.5f;

        if (dominantColours == null || dominantColours.isEmpty()) {
            return new float[]{energy, valence};
        }

        String[] colours = dominantColours.split(",");
        for (String hex : colours) {
            hex = hex.trim().replace("#", "");
            if (hex.length() < 6) continue;

            try {
                int r = Integer.parseInt(hex.substring(0, 2), 16);
                int g = Integer.parseInt(hex.substring(2, 4), 16);
                int b = Integer.parseInt(hex.substring(4, 6), 16);

                float brightness = (r + g + b) / 765f; // 0 to 1
                float warmth = (r - b) / 255f;          // negative = cool, positive = warm

                energy += brightness * 0.3f;
                valence += warmth * 0.2f;
            } catch (NumberFormatException ignored) {}
        }

        // Clamp values between 0 and 1
        energy = Math.min(1f, Math.max(0f, energy));
        valence = Math.min(1f, Math.max(0f, valence));

        return new float[]{energy, valence};
    }

    // Saves or updates the mood profile for a board
    private void saveMoodProfile(UUID boardId, float energy, float valence,
                                  float tempo, float acousticness,
                                  String colours, String moodLabel) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("Board not found"));

        MoodProfile profile = moodProfileRepository.findByBoardId(boardId)
                .orElse(MoodProfile.builder().board(board).build());

        profile.setEnergy(energy);
        profile.setValence(valence);
        profile.setTempo(tempo);
        profile.setAcousticness(acousticness);
        profile.setDominantColours(colours);

        moodProfileRepository.save(profile);

        // Update the board's mood label
        board.setMoodLabel(moodLabel);
        boardRepository.save(board);
    }
}