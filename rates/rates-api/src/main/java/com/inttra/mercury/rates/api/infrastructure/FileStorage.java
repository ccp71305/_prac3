package com.inttra.mercury.rates.api.infrastructure;

public interface FileStorage {
    void put(String bucket, String path, String content);

    String get(String bucket, String path);
}
