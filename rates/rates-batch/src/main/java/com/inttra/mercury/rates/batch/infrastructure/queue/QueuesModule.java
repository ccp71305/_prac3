package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.RatesFileDispatcher;
import com.inttra.mercury.rates.batch.application.persistence.RatesDynamoWriter;
import com.inttra.mercury.rates.batch.infrastructure.DropOffQueue;
import com.inttra.mercury.rates.batch.infrastructure.PickUpQueue;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;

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
    PickUpQueue createFilePickupQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        PickUpQueue sqsMessageQueue = new SQSPickUpQueue(amazonSQS, config.getFileQueueConfig());
        return new RateLimitingQueue(sqsMessageQueue, config.getFileQueueConfig());
    }

    @Provides
    @Singleton
    @Bindings.FileErrorQueue
    DropOffQueue createFileErrorQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        return new SQSDropOffQueue(amazonSQS, config.getFileQueueConfig().getQueueNameDlq());
    }

    @Provides
    @Singleton
    @Bindings.FileQueueReactor
    QueueReactor createFileQueueReactor(@Bindings.FileQueue PickUpQueue fileQueue, RatesFileDispatcher ratesFileDispatcher) {
        return new QueueReactor(fileQueue, ratesFileDispatcher);
    }

    @Provides
    @Singleton
    @Bindings.DynamoPickUpQueue
    PickUpQueue createDynamoPickUpQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        return new SQSPickUpQueue(amazonSQS, config.getDynamoBackpressureQueueConfig());
    }

    @Provides
    @Singleton
    @Bindings.DynamoDropOffQueue
    DropOffQueue createDynamoDropOffQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        return new SQSDropOffQueue(amazonSQS, config.getDynamoBackpressureQueueConfig().getQueueName());
    }

    @Provides
    @Singleton
    @Bindings.DynamoErrorDropOffQueue
    DropOffQueue createDynamoDropOffErrorQueue(AmazonSQS amazonSQS, RatesBatchApplicationConfig config) {
        return new SQSDropOffQueue(amazonSQS, config.getDynamoBackpressureQueueConfig().getQueueNameDlq());
    }

    @Provides
    @Singleton
    @Bindings.DynamoBackpressureReactor
    QueueReactor createDynamoBackpressureQueueReactor(@Bindings.DynamoPickUpQueue PickUpQueue queue,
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
