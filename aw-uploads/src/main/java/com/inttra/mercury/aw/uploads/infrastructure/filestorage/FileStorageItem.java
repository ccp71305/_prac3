package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public final class FileStorageItem {
    private final FileStorageItemAddress address;
    private final FileStorageItemMetaData metaData;
    private final String content;
}
