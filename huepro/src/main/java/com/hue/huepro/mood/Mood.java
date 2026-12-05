package com.hue.huepro.mood;

import java.util.List;
import java.util.Optional;

public enum Mood {

    EUPHORIC("Euphoric",
            List.of("colorful festival lights", "summer party crowd", "vibrant street colors"),
            List.of("feel good dance hits", "upbeat pop", "happy summer songs")),
    AGGRESSIVE("Aggressive",
            List.of("storm dark clouds", "neon city night", "red smoke dramatic"),
            List.of("hard rock", "intense workout", "metal essentials")),
    PEACEFUL("Peaceful",
            List.of("misty forest morning", "calm lake sunrise", "soft nature light"),
            List.of("calm acoustic", "peaceful piano", "ambient relaxing")),
    MELANCHOLIC("Melancholic",
            List.of("rainy window city", "foggy empty street", "lonely blue evening"),
            List.of("sad indie", "melancholic songs", "rainy day playlist")),
    NOSTALGIC("Nostalgic",
            List.of("vintage film grain", "old polaroid photos", "faded retro street"),
            List.of("90s hits", "nostalgic classics", "retro pop")),
    DREAMY("Dreamy",
            List.of("pastel clouds sky", "soft glow bokeh", "dreamy purple sunset"),
            List.of("dream pop", "shoegaze", "chillwave")),
    DARK("Dark",
            List.of("dark moody architecture", "black and white shadows", "night forest"),
            List.of("dark ambient", "dark electronic", "moody synth")),
    ROMANTIC("Romantic",
            List.of("candlelight evening", "pink sunset couple", "soft roses"),
            List.of("romantic ballads", "love songs", "slow jams"));

    private final String label;
    private final List<String> imageQueries;
    private final List<String> musicQueries;

    Mood(String label, List<String> imageQueries, List<String> musicQueries) {
        this.label = label;
        this.imageQueries = imageQueries;
        this.musicQueries = musicQueries;
    }

    public String getLabel() {
        return label;
    }

    public List<String> getImageQueries() {
        return imageQueries;
    }

    public List<String> getMusicQueries() {
        return musicQueries;
    }

    public static Optional<Mood> fromKey(String key) {
        if (key == null) return Optional.empty();
        for (Mood mood : values()) {
            if (mood.name().equalsIgnoreCase(key.trim())) return Optional.of(mood);
        }
        return Optional.empty();
    }
}