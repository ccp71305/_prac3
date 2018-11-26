package com.inttra.mercury.aw.uploads.application;

import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.AttributeValuePair;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageItemMetaData;

import java.util.Arrays;

@Singleton
public final class StorageItemMetaDataBuilder {
    private static final String UNIQUE_ID_ATTRIBUTE = "uploadTrackingId";
    private static final String COMPANY_ID_ATTRIBUTE = "inttraCompanyId";
    private static final String SOURCE_ATTRIBUTE = "source";
    private static final String SOURCE_VALUE = "aw-uploads";
    private static final String FILE_NAME_ATTRIBUTE = "fileName";

    public FileStorageItemMetaData create(Integer companyId, String fileName, String uniqueId) {
        return FileStorageItemMetaData.builder()
                .metaData(Arrays.asList(
                        new AttributeValuePair(UNIQUE_ID_ATTRIBUTE, uniqueId),
                        new AttributeValuePair(COMPANY_ID_ATTRIBUTE, companyId.toString()),
                        new AttributeValuePair(SOURCE_ATTRIBUTE, SOURCE_VALUE),
                        new AttributeValuePair(FILE_NAME_ATTRIBUTE, fileName)
                ))
                .build();
    }
}
