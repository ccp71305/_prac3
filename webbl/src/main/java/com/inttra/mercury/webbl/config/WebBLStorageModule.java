package com.inttra.mercury.webbl.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.factory.StorageClientFactory;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk S3 storage configuration for WebBL service.
 * Provides StorageClient using cloud-sdk-aws factory (AWS SDK 2.x).
 *
 * <p>Replaces direct AmazonS3 (SDK 1.x) binding from WebBLInjector.
 */
@Slf4j
public class WebBLStorageModule extends AbstractModule {

    private final WebBLConfig config;

    public WebBLStorageModule(WebBLConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }
        this.config = config;
    }

    @Override
    protected void configure() {
        log.info("Configuring WebBL Storage module (S3) ...");
    }

    /**
     * Provides StorageClient for S3 using cloud-sdk-aws factory.
     * Uses default AWS configuration (region from environment, default credentials).
     *
     * @return A configured StorageClient instance for S3 operations
     */
    @Provides
    @Singleton
    public StorageClient provideStorageClient() {
        log.info("Creating S3 StorageClient using cloud-sdk-aws factory");
        StorageClient storageClient = StorageClientFactory.createDefaultS3Client();
        log.info("S3 StorageClient created successfully");
        return storageClient;
    }
}
