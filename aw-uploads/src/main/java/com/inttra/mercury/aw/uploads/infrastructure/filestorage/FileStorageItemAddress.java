package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public final class FileStorageItemAddress {
    private final String bucket;
    private final String path;
}
