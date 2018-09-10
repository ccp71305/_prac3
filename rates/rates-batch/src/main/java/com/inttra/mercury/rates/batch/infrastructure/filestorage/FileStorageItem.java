package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.inttra.mercury.rates.batch.application.MetaData;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Builder
@Value
public class FileStorageItem {
    private static final String PICKUP_FILE_NAME_KEY = "pickupFileName";

    private final String bucket;
    private final String path;
    private final String originalFileName;
    private final long size;
    private final LocalDateTime createdTimeUTC;

    public static FileStorageItem from(MetaData metaData) {
        return FileStorageItem.builder()
                .bucket(metaData.getBucket())
                .path(metaData.getFileName())
                .originalFileName(metaData.getProjections().get(PICKUP_FILE_NAME_KEY))
                .build();
    }
}
