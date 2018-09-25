package com.inttra.mercury.rates.batch.infrastructure;

public interface FileStorage {
    void put(String bucket, String path, String content);

    String get(String bucket, String path);

    String head(String bucket, String path, int sizeInBytes);
}
