package com.hue.huepro.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class LocalImageStorage implements ImageStorage {

    private static final Logger log = LoggerFactory.getLogger(LocalImageStorage.class);

    // Keys are generated here (UUID plus extension), never taken from the client
    private static final Pattern KEY = Pattern.compile("^[0-9a-f\\-]{36}\\.(jpg|png)$");

    private final Path root;
    private final String baseUrl;

    public LocalImageStorage(@Value("${app.upload.dir}") String dir,
                             @Value("${app.upload.public-base-url}") String publicBaseUrl) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
        this.baseUrl = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;
    }

    @Override
    public StoredImage store(byte[] bytes, String extension) {
        if (!extension.equals("jpg") && !extension.equals("png")) {
            throw new IllegalArgumentException("Unsupported image type");
        }

        String key = UUID.randomUUID() + "." + extension;
        try {
            Files.write(root.resolve(key), bytes, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store the image", e);
        }
        return new StoredImage(key, baseUrl + "/uploads/" + key);
    }

    @Override
    public void delete(String key) {
        if (key == null || !KEY.matcher(key).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(key));
        } catch (IOException e) {
            log.warn("Could not delete stored image {}: {}", key, e.getMessage());
        }
    }
}