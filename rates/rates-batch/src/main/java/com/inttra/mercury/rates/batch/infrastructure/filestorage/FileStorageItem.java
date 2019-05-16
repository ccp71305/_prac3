package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.inttra.atlantida.appianway.MetaData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileStorageItem {
    private String bucket;
    private String path;
    private String originalFileName;

    public static FileStorageItem from(MetaData metaData) {
        return FileStorageItem.builder()
                .bucket(metaData.getBucket())
                .path(metaData.getFileName())
                .originalFileName(metaData.getOriginalFilename()
                        .orElseThrow(() -> new RuntimeException("No original filename provided")))
                .build();
    }
}
