package com.inttra.mercury.cfast.batch.infrastructure.modules;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.queue.DropOffQueue;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.mercury.cfast.batch.infrastructure.configs.CfastBatchApplicationConfig;
import com.inttra.mercury.cfast.batch.application.CfastBatchDynamoWriter;
import com.inttra.mercury.cfast.batch.application.CfastBatchFileDispatcher;
import com.inttra.atlantida.queue.QueueReactor;
import com.inttra.atlantida.queue.SQSDropOffQueue;
import com.inttra.atlantida.queue.SQSPickUpQueue;

public class QueuesModule extends AbstractModule {
    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonSQS createAmazonSQS(CfastBatchApplicationConfig config) {
        return AmazonSQSClientBuilder.standard()
                .withCredentials(getCredentialsProvider(config.getTestingPurposeConfig()))
                .withEndpointConfiguration(getEndpointConfiguration(config.getTestingPurposeConfig()))
                .build();
    }

    @Provides
    @Singleton
    @Bindings.FileQueue
    PickUpQueue createFilePickupQueue(AmazonSQS amazonSQS, CfastBatchApplicationConfig config) {
        return new SQSPickUpQueue(amazonSQS, config.getFileQueueConfig());
    }

    @Provides
    @Singleton
    @Bindings.FileErrorDropOffQueue
    DropOffQueue createFileErrorQueue(AmazonSQS amazonSQS, CfastBatchApplicationConfig config) {
        return new SQSDropOffQueue(amazonSQS, config.getFileQueueConfig().getDeadLetterQueueName());
    }

    @Provides
    @Singleton
    @Bindings.FileQueueReactor
    QueueReactor createFileQueueReactor(@Bindings.FileQueue PickUpQueue fileQueue, CfastBatchFileDispatcher ratesFileDispatcher) {
        return new QueueReactor(fileQueue, ratesFileDispatcher);
    }

    @Provides
    @Singleton
    @Bindings.DynamoPickUpQueue
    PickUpQueue createDynamoPickUpQueue(AmazonSQS amazonSQS, CfastBatchApplicationConfig config) {
        return new SQSPickUpQueue(amazonSQS, config.getDynamoBackpressureQueueConfig());
    }

    @Provides
    @Singleton
    @Bindings.DynamoDropOffQueue
    DropOffQueue createDynamoDropOffQueue(AmazonSQS amazonSQS, CfastBatchApplicationConfig config) {
        return new SQSDropOffQueue(amazonSQS, config.getDynamoBackpressureQueueConfig().getQueueName());
    }

    @Provides
    @Singleton
    @Bindings.DynamoErrorDropOffQueue
    DropOffQueue createDynamoDropOffErrorQueue(AmazonSQS amazonSQS, CfastBatchApplicationConfig config) {
        return new SQSDropOffQueue(amazonSQS, config.getDynamoBackpressureQueueConfig().getDeadLetterQueueName());
    }

    @Provides
    @Singleton
    @Bindings.DynamoBackpressureReactor
    QueueReactor createDynamoBackpressureQueueReactor(@Bindings.DynamoPickUpQueue PickUpQueue queue,
                                                      CfastBatchDynamoWriter dynamoWriter) {
        return new QueueReactor(queue, dynamoWriter);
    }


    private AwsClientBuilder.EndpointConfiguration getEndpointConfiguration(TestingPurposeConfig config) {
        if (config != null && config.getSqsServiceEndpoint() != null && config.getSigningRegion() != null) {
            return new AwsClientBuilder.EndpointConfiguration(config.getSqsServiceEndpoint(), config.getSigningRegion());
        }
        return null;
    }

    private AWSCredentialsProvider getCredentialsProvider(TestingPurposeConfig config) {
        if (config != null && config.getSqsServiceEndpoint() != null && config.getSigningRegion() != null) {
            return new AWSStaticCredentialsProvider(new BasicAWSCredentials("fake", "fake"));
        }
        return null;
    }
}
