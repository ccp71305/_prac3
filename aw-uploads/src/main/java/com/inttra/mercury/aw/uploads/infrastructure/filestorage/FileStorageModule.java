package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsApplicationConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.TestConfiguration;

public class FileStorageModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(FileStorage.class).to(S3FileStorage.class);
    }

    @Provides
    @Singleton
    AmazonS3 createAmazonS3(AwUploadsApplicationConfiguration config) {
        AmazonS3ClientBuilder builder = AmazonS3ClientBuilder.standard();

        TestConfiguration testConfiguration = config.getTestConfiguration();
        if (testConfiguration != null) {
            builder.withCredentials(
                    new AWSStaticCredentialsProvider(
                            new BasicAWSCredentials("fake", "fake")));
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            testConfiguration.getS3AWSConfiguration().getEndpoint(),
                            testConfiguration.getS3AWSConfiguration().getRegion()));
            builder.withPathStyleAccessEnabled(true);
        }

        return builder.build();
    }
}
