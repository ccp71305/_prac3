package com.inttra.atlantida.filestorage;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.AWSEndpointConfig;

public class S3ClientModule extends AbstractModule {
    private final AWSEndpointConfig testPurposeConfig;

    public S3ClientModule(AWSEndpointConfig testPurposeConfig) {
        this.testPurposeConfig = testPurposeConfig;
    }

    public S3ClientModule() {
        this.testPurposeConfig = null;
    }

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonS3 createAmazonSQS() {
        AmazonS3ClientBuilder builder = AmazonS3ClientBuilder.standard();
        if (testPurposeConfig != null) {
            builder.withCredentials(
                    new AWSStaticCredentialsProvider(
                            new BasicAWSCredentials("fake", "fake")));
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            testPurposeConfig.getServiceEndpoint(),
                            testPurposeConfig.getSigningRegion()));
        }
        return builder.build();
    }
}
