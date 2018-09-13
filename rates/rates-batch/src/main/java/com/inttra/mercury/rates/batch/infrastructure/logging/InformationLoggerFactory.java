package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.InformationLogger;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;

@Singleton
public class InformationLoggerFactory {
    private final S3FileStorage s3FileStorage;

    @Inject
    public InformationLoggerFactory(S3FileStorage s3FileStorage) {
        this.s3FileStorage = s3FileStorage;
    }

    public InformationLogger getS3InformationLogger(String bucket, String folder) {
        return new S3InformationLogger(s3FileStorage, bucket, folder);
    }

    public InformationLogger getS3InformationLoggerWithFileName(S3InformationLogger informationLogger, String fileName) {
        return new S3InformationLoggerWithFileName(informationLogger, fileName);
    }
}
