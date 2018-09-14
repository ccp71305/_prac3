package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;

public class FileStorageModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(FileStorage.class).to(S3FileStorage.class);
    }

    @Provides
    @Singleton
    AmazonS3 createAmazonS3(RatesBatchApplicationConfig config) {
        return AmazonS3ClientBuilder.standard()
                .withCredentials(getCredentialsProvider(config.getTestingPurposeConfig()))
                .withEndpointConfiguration(getEndpointConfiguration(config.getTestingPurposeConfig()))
                .build();
    }

    private AwsClientBuilder.EndpointConfiguration getEndpointConfiguration(TestingPurposeConfig config) {
        if (config != null && config.getS3ServiceEndpoint() != null && config.getS3SigningRegion() != null) {
            return new AwsClientBuilder.EndpointConfiguration(config.getS3ServiceEndpoint(), config.getS3SigningRegion());
        }
        return null;
    }

    private AWSCredentialsProvider getCredentialsProvider(TestingPurposeConfig config) {
        if (config != null && config.getS3ServiceEndpoint() != null && config.getS3ServiceEndpoint() != null) {
            return new AWSStaticCredentialsProvider(new BasicAWSCredentials("fake", "fake"));
        }
        return null;
    }
}
