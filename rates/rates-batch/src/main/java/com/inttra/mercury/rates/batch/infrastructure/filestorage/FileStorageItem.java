package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.inttra.mercury.rates.batch.infrastructure.appianway.MetaData;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Builder
@Value
public class FileStorageItem {
    private final String bucket;
    private final String path;
    private final String originalFileName;
    private final long size;
    private final LocalDateTime createdTimeUTC;

    public static FileStorageItem from(MetaData metaData) {
        return FileStorageItem.builder()
                .bucket(metaData.getBucket())
                .path(metaData.getFileName())
                .originalFileName(metaData.getOriginalFilename()
                        .orElseThrow(() -> new RuntimeException("No original filename provided")))
                .build();
    }
}
