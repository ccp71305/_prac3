package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.RatesFileDispatcher;
import com.inttra.mercury.rates.batch.application.persistence.RatesDynamoWriter;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.TestingPurposeConfig;

public class QueuesModule extends AbstractModule {
    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonSQS createAmazonSQS(RatesBatchApplicationConfig config) {
        return AmazonSQSClientBuilder.standard()
                .withCredentials(getCredentialsProvider(config.getTestingPurposeConfig()))
                .withEndpointConfiguration(getEndpointConfiguration(config.getTestingPurposeConfig()))
                .build();
    }

    @Provides
    @Singleton
    @Bindings.FileQueue
    MessageQueue createFileQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        SQSMessageQueue sqsMessageQueue = new SQSMessageQueue(amazonSQS, config.getFileQueueConfig());
        return new RateLimitingQueue(sqsMessageQueue, config.getFileQueueConfig());
    }

    @Provides
    @Singleton
    @Bindings.FileQueueReactor
    QueueReactor createFileQueueReactor(@Bindings.FileQueue MessageQueue fileQueue, RatesFileDispatcher ratesFileDispatcher) {
        return new QueueReactor(fileQueue, ratesFileDispatcher);
    }

    @Provides
    @Singleton
    @Bindings.DynamoBackpressureQueue
    MessageQueue createDynamoBackpressureQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        SQSMessageQueue sqsMessageQueue = new SQSMessageQueue(amazonSQS, config.getDynamoBackpressureQueueConfig());
        return new RateLimitingQueue(sqsMessageQueue, config.getDynamoBackpressureQueueConfig());
    }

    @Provides
    @Singleton
    @Bindings.DynamoBackpressureReactor
    QueueReactor createDynamoBackpressureQueueReactor(@Bindings.DynamoBackpressureQueue MessageQueue queue,
                                                      RatesDynamoWriter dynamoWriter) {
        return new QueueReactor(queue, dynamoWriter);
    }


    private AwsClientBuilder.EndpointConfiguration getEndpointConfiguration(TestingPurposeConfig config) {
        if (config != null && config.getSqsServiceEndpoint() != null && config.getSqsSigningRegion() != null) {
            return new AwsClientBuilder.EndpointConfiguration(config.getSqsServiceEndpoint(), config.getSqsSigningRegion());
        }
        return null;
    }

    private AWSCredentialsProvider getCredentialsProvider(TestingPurposeConfig config) {
        if (config != null && config.getSqsServiceEndpoint() != null && config.getSqsServiceEndpoint() != null) {
            return new AWSStaticCredentialsProvider(new BasicAWSCredentials("fake", "fake"));
        }
        return null;
    }
}
