package com.hue.huepro.service;

import com.hue.huepro.entity.User;
import com.hue.huepro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import java.net.URI;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
public class SpotifyService {

    @Value("${spotify.client.id}")
    private String clientId;

    @Value("${spotify.client.secret}")
    private String clientSecret;

    @Value("${spotify.redirect.uri}")
    private String redirectUri;

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    public SpotifyService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.restTemplate = new RestTemplate();
    }

    // Step 1 — Build the Spotify login URL to redirect the user to
    public String buildAuthorizationUrl() {
        return UriComponentsBuilder
                .fromUri(URI.create("https://accounts.spotify.com/authorize"))
                .queryParam("client_id", clientId)
                .queryParam("response_type", "code")
                .queryParam("redirect_uri", redirectUri)
                .queryParam("scope", "user-read-private user-read-email playlist-read-private playlist-read-collaborative")
                .build()
                .toUriString();
    }

    // Step 2 — Exchange the code Spotify sends back for real tokens
    public Map<String, Object> exchangeCodeForTokens(String code) {
        String credentials = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + credentials);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("redirect_uri", redirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(
                "https://accounts.spotify.com/api/token",
                request,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );

        return response.getBody();
    }

    // Step 3 — Fetch the Spotify user's profile
    public Map<String, Object> getSpotifyUserProfile(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                "https://api.spotify.com/v1/me",
                HttpMethod.GET,
                request,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );

        return response.getBody();
    }

    // Step 4 — Save or update the Spotify tokens on the user's account
    public void saveSpotifyTokens(UUID userId, String accessToken, String refreshToken) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setSpotifyAccessToken(accessToken);
        user.setSpotifyRefreshToken(refreshToken);
        userRepository.save(user);
    }

    // Refresh an expired Spotify access token
    public String refreshAccessToken(String refreshToken) {
        String credentials = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + credentials);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(
                "https://accounts.spotify.com/api/token",
                request,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );

        Map<String, Object> responseBody = response.getBody();
        return (String) responseBody.get("access_token");
    }
    // Get tracks from a playlist
public Map<String, Object> getPlaylistTracks(String accessToken, String playlistId) {
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + accessToken);
    HttpEntity<Void> request = new HttpEntity<>(headers);

    ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            "https://api.spotify.com/v1/playlists/" + playlistId + "/tracks",
            HttpMethod.GET,
            request,
            (Class<Map<String, Object>>) (Class<?>) Map.class
    );

    return response.getBody();
}

// Get average audio features across all tracks in a playlist
public float[] getAverageAudioFeatures(String accessToken, String playlistId) {
    Map<String, Object> tracksData = getPlaylistTracks(accessToken, playlistId);
    List<Map<String, Object>> items = (List<Map<String, Object>>) tracksData.get("items");

    if (items == null || items.isEmpty()) {
        return new float[]{0.5f, 0.5f, 120f, 0.5f};
    }

    // Collect track IDs
    List<String> trackIds = new ArrayList<>();
    for (Map<String, Object> item : items) {
        Map<String, Object> track = (Map<String, Object>) item.get("track");
        if (track != null && track.get("id") != null) {
            trackIds.add((String) track.get("id"));
        }
    }

    if (trackIds.isEmpty()) {
        return new float[]{0.5f, 0.5f, 120f, 0.5f};
    }

    // Fetch audio features for all tracks
    String ids = String.join(",", trackIds.subList(0, Math.min(trackIds.size(), 50)));
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + accessToken);
    HttpEntity<Void> request = new HttpEntity<>(headers);

    ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            "https://api.spotify.com/v1/audio-features?ids=" + ids,
            HttpMethod.GET,
            request,
            (Class<Map<String, Object>>) (Class<?>) Map.class
    );

    List<Map<String, Object>> audioFeatures =
            (List<Map<String, Object>>) response.getBody().get("audio_features");

    // Compute averages
    float totalEnergy = 0, totalValence = 0, totalTempo = 0, totalAcousticness = 0;
    int count = 0;

    for (Map<String, Object> feature : audioFeatures) {
        if (feature == null) continue;
        totalEnergy += ((Number) feature.get("energy")).floatValue();
        totalValence += ((Number) feature.get("valence")).floatValue();
        totalTempo += ((Number) feature.get("tempo")).floatValue();
        totalAcousticness += ((Number) feature.get("acousticness")).floatValue();
        count++;
    }

    if (count == 0) return new float[]{0.5f, 0.5f, 120f, 0.5f};

    return new float[]{
            totalEnergy / count,
            totalValence / count,
            totalTempo / count,
            totalAcousticness / count
    };
}

// Get Spotify track recommendations based on mood targets
public Map<String, Object> getRecommendations(String accessToken,
                                               float targetEnergy,
                                               float targetValence) {
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + accessToken);
    HttpEntity<Void> request = new HttpEntity<>(headers);

    String url = UriComponentsBuilder
            .fromUri(URI.create("https://api.spotify.com/v1/recommendations"))
            .queryParam("limit", 20)
            .queryParam("seed_genres", "pop,indie,electronic")
            .queryParam("target_energy", targetEnergy)
            .queryParam("target_valence", targetValence)
            .build()
            .toUriString();

    ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            request,
            (Class<Map<String, Object>>) (Class<?>) Map.class
    );

    return response.getBody();
}
}