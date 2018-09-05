package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.inttra.mercury.rates.batch.infrastructure.FileStorage;

import java.util.HashMap;
import java.util.Map;

public class InMemoryStorage implements FileStorage {

    private static final String SEPARATOR = "://";
    private final Map<String, String> fileToContent = new HashMap<>();

    @Override
    public void put(String bucket, String path, String content) {
        fileToContent.put(bucket + SEPARATOR + path, content);
    }

    @Override
    public String get(String bucket, String path) {
        return fileToContent.get(bucket + SEPARATOR + path);
    }
}
