package com.hue.huepro.storage;

public interface ImageStorage {

    StoredImage store(byte[] bytes, String extension);

    void delete(String key);

    record StoredImage(String key, String url) {}
}