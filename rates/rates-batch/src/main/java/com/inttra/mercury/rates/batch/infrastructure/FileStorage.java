package com.inttra.mercury.rates.batch.infrastructure;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;

@ImplementedBy(S3FileStorage.class)
public interface FileStorage {
    void put(String bucket, String path, String content);

    String get(String bucket, String path);

    String head(String bucket, String path, int sizeInBytes);
}
