package com.hue.huepro.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.hue.huepro.dto.response.TrackResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class SpotifyService {

    private static final String TOKEN_URL = "https://accounts.spotify.com/api/token";
    private static final String SEARCH_URL = "https://api.spotify.com/v1/search";
    private static final int MAX_SEARCH_LIMIT = 10; // Spotify's cap for development-mode apps

    @Value("${spotify.client.id}")
    private String clientId;

    @Value("${spotify.client.secret}")
    private String clientSecret;

    private final RestTemplate restTemplate;

    // App-level token (client credentials flow). Search needs no user login.
    private String appToken;
    private Instant appTokenExpiry = Instant.EPOCH;

    public SpotifyService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restTemplate = new RestTemplate(factory);
    }

    public List<TrackResponse> searchTracks(String query, int limit) {
        URI uri = UriComponentsBuilder.fromUriString(SEARCH_URL)
                .queryParam("q", query)
                .queryParam("type", "track")
                .queryParam("limit", Math.min(Math.max(limit, 1), MAX_SEARCH_LIMIT))
                .build()
                .encode()
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getAppToken());

        JsonNode root = restTemplate
                .exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class)
                .getBody();

        List<TrackResponse> results = new ArrayList<>();
        if (root == null) return results;

        for (JsonNode item : root.path("tracks").path("items")) {
            results.add(TrackResponse.builder()
                    .spotifyTrackId(item.path("id").asText())
                    .title(item.path("name").asText())
                    .artist(item.path("artists").path(0).path("name").asText())
                    .albumArtUrl(pickImage(item.path("album").path("images")))
                    .build());
        }
        return results;
    }

    // Spotify lists images largest first; the middle one (about 300px) is enough for a card
    private String pickImage(JsonNode images) {
        JsonNode chosen = images.has(1) ? images.get(1) : images.path(0);
        return chosen.path("url").asText(null);
    }

    private synchronized String getAppToken() {
        if (appToken != null && Instant.now().isBefore(appTokenExpiry.minusSeconds(30))) {
            return appToken;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(clientId, clientSecret);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");

        JsonNode response = restTemplate.postForObject(
                TOKEN_URL, new HttpEntity<>(body, headers), JsonNode.class);

        if (response == null || !response.hasNonNull("access_token")) {
            throw new IllegalStateException("Spotify returned no access token");
        }

        appToken = response.get("access_token").asText();
        appTokenExpiry = Instant.now().plusSeconds(response.path("expires_in").asLong(3600));
        return appToken;
    }
}