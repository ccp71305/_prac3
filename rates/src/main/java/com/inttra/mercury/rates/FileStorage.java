package com.inttra.mercury.rates;

public interface FileStorage {
    void put(String bucket, String path, String content);

    String get(String bucket, String path);
}
