package com.inttra.mercury.sqs;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

import java.util.Optional;

public class SQSClientModule extends AbstractModule {
    private final Optional<AWSConfig> optionalAWSConfig;

    public SQSClientModule(AWSConfig optionalAWSConfig) {
        this.optionalAWSConfig = Optional.of(optionalAWSConfig);
    }

    public SQSClientModule() {
        this.optionalAWSConfig = Optional.empty();
    }

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonSQS createAmazonSQS() {
        AmazonSQSClientBuilder builder = AmazonSQSClientBuilder.standard();
        optionalAWSConfig.ifPresent(awsConfig -> {
            builder.withCredentials(
                    new AWSStaticCredentialsProvider(
                            new BasicAWSCredentials("fake", "fake")));
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            awsConfig.getServiceEndpoint(),
                            awsConfig.getSigningRegion()));
        });
        return builder.build();
    }
}
