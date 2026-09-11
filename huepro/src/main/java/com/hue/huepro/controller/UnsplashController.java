package com.hue.huepro.controller;

import com.hue.huepro.service.UnsplashService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/unsplash")
public class UnsplashController {

    private final UnsplashService unsplashService;

    public UnsplashController(UnsplashService unsplashService) {
        this.unsplashService = unsplashService;
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchImages(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int perPage) {
        try {
            Map<String, Object> results = unsplashService.searchImages(query, page, perPage);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/search/colour")
    public ResponseEntity<?> searchByColour(
            @RequestParam String query,
            @RequestParam String colour,
            @RequestParam(defaultValue = "1") int page) {
        try {
            Map<String, Object> results = unsplashService.searchImagesByColour(query, colour, page);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/random")
    public ResponseEntity<?> getRandomImage(@RequestParam String query) {
        try {
            Map<String, Object> result = unsplashService.getRandomImage(query);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}