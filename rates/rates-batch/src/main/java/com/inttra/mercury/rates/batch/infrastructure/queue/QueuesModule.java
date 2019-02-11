package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.amazonaws.services.sqs.AmazonSQS;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.queue.DropOffQueue;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueReactor;
import com.inttra.atlantida.queue.RateLimitingQueue;
import com.inttra.atlantida.queue.SQSDropOffQueue;
import com.inttra.atlantida.queue.SQSPickUpQueue;
import com.inttra.mercury.rates.batch.application.RatesFileDispatcher;
import com.inttra.mercury.rates.batch.application.persistence.RatesDynamoWriter;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;

public class QueuesModule extends AbstractModule {
    @Override
    protected void configure() {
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
        return new SQSDropOffQueue(amazonSQS, config.getFileQueueConfig().getDeadLetterQueueName());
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
        return new SQSDropOffQueue(amazonSQS, config.getDynamoBackpressureQueueConfig().getDeadLetterQueueName());
    }

    @Provides
    @Singleton
    @Bindings.DynamoBackpressureReactor
    QueueReactor createDynamoBackpressureQueueReactor(@Bindings.DynamoPickUpQueue PickUpQueue queue,
                                                      RatesDynamoWriter dynamoWriter) {
        return new QueueReactor(queue, dynamoWriter);
    }
}
