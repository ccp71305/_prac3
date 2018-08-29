package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;

public class FileStorageModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.defaultClient());
        bind(FileStorage.class).to(S3FileStorage.class);
    }
}
