package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.inttra.mercury.rates.batch.infrastructure.appianway.MetaData;
import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class FileStorageItem {
    private final String bucket;
    private final String path;
    private final String originalFileName;

    public static FileStorageItem from(MetaData metaData) {
        return FileStorageItem.builder()
                .bucket(metaData.getBucket())
                .path(metaData.getFileName())
                .originalFileName(metaData.getOriginalFilename()
                        .orElseThrow(() -> new RuntimeException("No original filename provided")))
                .build();
    }
}
