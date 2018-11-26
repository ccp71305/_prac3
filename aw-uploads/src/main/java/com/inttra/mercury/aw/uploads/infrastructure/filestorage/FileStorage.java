package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import com.amazonaws.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

public interface FileStorage {
    void put(FileStorageItemAddress address, FileStorageItemMetaData metaData, InputStream content);

    default void put(FileStorageItemAddress address, FileStorageItemMetaData metaData, String content) {
        put(address, metaData, new ByteArrayInputStream(content.getBytes(StringUtils.UTF8)));
    }

    FileStorageItem get(FileStorageItemAddress fileStorageItemAddress);
}
