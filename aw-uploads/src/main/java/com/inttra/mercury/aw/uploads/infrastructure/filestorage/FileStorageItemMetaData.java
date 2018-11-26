package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public final class FileStorageItemMetaData {
    private final List<AttributeValuePair> metaData;
}
