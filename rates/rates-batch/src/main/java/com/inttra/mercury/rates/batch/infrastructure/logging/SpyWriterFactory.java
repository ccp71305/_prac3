package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;

@Singleton
public class SpyWriterFactory {
    private final S3FileStorage s3FileStorage;
    private final UniqueIdFactory idFactory;

    @Inject
    public SpyWriterFactory(S3FileStorage s3FileStorage, UniqueIdFactory idFactory) {
        this.s3FileStorage = s3FileStorage;
        this.idFactory = idFactory;
    }

    public SpyWriter getS3SpyWriter(String bucket, String folder) {
        return new S3SpyWriter(s3FileStorage, idFactory, bucket, folder);
    }
}
