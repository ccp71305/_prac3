package com.inttra.mercury.cam.config;

import com.amazonaws.services.dynamodbv2.streamsadapter.AmazonDynamoDBStreamsAdapterClient;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.KinesisClientLibConfiguration;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.amazonaws.services.kinesis.metrics.impl.NullMetricsFactory;
import com.google.inject.Inject;
import com.inttra.mercury.cam.stream.CustomerRecordProcessorFactory;

import java.util.concurrent.ExecutorService;

public class CustomerStreamWorker extends Worker {

    @Inject
    public CustomerStreamWorker(DynamoDbConfig dynamoDbConfig,
                                ExecutorService executorService,
                                CustomerRecordProcessorFactory customerRecordProcessorFactory,
                                AmazonDynamoDBStreamsAdapterClient streamsAdapterClient,
                                KinesisClientLibConfiguration kinesisClientConfig) {
        super(customerRecordProcessorFactory, kinesisClientConfig, streamsAdapterClient, dynamoDbConfig.getClient(), new NullMetricsFactory(), executorService);
    }
}
