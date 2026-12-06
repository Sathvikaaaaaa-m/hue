package com.hue.huepro.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

@Service
public class UnsplashService {

    private static final String SEARCH_URL = "https://api.unsplash.com/search/photos";

    @Value("${unsplash.access.key}")
    private String accessKey;

    private final RestTemplate restTemplate;

    public UnsplashService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restTemplate = new RestTemplate(factory);
    }

    public Map<String, Object> searchImages(String query, int page, int perPage) {
        return get(UriComponentsBuilder.fromUriString(SEARCH_URL)
                .queryParam("query", query)
                .queryParam("page", Math.max(page, 1))
                .queryParam("per_page", Math.min(Math.max(perPage, 1), 30)));
    }

    public Map<String, Object> searchImagesByColour(String query, String colour, int page) {
        return get(UriComponentsBuilder.fromUriString(SEARCH_URL)
                .queryParam("query", query)
                .queryParam("color", colour)
                .queryParam("page", Math.max(page, 1))
                .queryParam("per_page", 12));
    }

    private Map<String, Object> get(UriComponentsBuilder builder) {
        // encode() escapes & and = inside values, so user input can't add query parameters
        URI uri = builder.build().encode().toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Client-ID " + accessKey);

        return restTemplate.exchange(
                uri,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<Map<String, Object>>() {}
        ).getBody();
    }
}