package com.inttra.atlantida.queue;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.AWSEndpointConfig;

public class SQSClientModule extends AbstractModule {
    private final AWSEndpointConfig testPurposeConfig;

    public SQSClientModule(AWSEndpointConfig testPurposeConfig) {
        this.testPurposeConfig = testPurposeConfig;
    }

    public SQSClientModule() {
        this.testPurposeConfig = null;
    }

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonSQS createAmazonSQS() {
        AmazonSQSClientBuilder builder = AmazonSQSClientBuilder.standard();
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
