package com.hue.huepro.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Service
public class UnsplashService {

    @Value("${unsplash.access.key}")
    private String accessKey;

    private final RestTemplate restTemplate;

    public UnsplashService() {
        this.restTemplate = new RestTemplate();
    }

    // Search images by keyword
    public Map<String, Object> searchImages(String query, int page, int perPage) {
        String url = UriComponentsBuilder
                .fromUri(URI.create("https://api.unsplash.com/search/photos"))
                .queryParam("query", query)
                .queryParam("page", page)
                .queryParam("per_page", perPage)
                .build()
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Client-ID " + accessKey);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );

        return response.getBody();
    }

    // Search images by colour — Unsplash supports colour filtering natively
    public Map<String, Object> searchImagesByColour(String query, String colour, int page) {
        String url = UriComponentsBuilder
                .fromUri(URI.create("https://api.unsplash.com/search/photos"))
                .queryParam("query", query)
                .queryParam("color", colour)
                .queryParam("page", page)
                .queryParam("per_page", 12)
                .build()
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Client-ID " + accessKey);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );

        return response.getBody();
    }

    // Get a single random image by keyword — useful for auto-generating board covers
    public Map<String, Object> getRandomImage(String query) {
        String url = UriComponentsBuilder
                .fromUri(URI.create("https://api.unsplash.com/photos/random"))
                .queryParam("query", query)
                .queryParam("count", 1)
                .build()
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Client-ID " + accessKey);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );

        return response.getBody();
    }
}