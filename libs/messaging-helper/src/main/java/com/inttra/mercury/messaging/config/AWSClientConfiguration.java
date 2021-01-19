package com.inttra.mercury.messaging.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;

public class AWSClientConfiguration {
    private final static RetryPolicy retryPolicy = new RetryPolicy(
            new AwsRetryCondition(),
            new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
            3,
            false);

    public final static ClientConfiguration sqs_reader = new ClientConfiguration()
            .withMaxErrorRetry(3)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(1000)
            .withMaxConnections(50);

    public final static ClientConfiguration sqs_writer = new ClientConfiguration()
            .withMaxErrorRetry(3)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(1000)
            .withClientExecutionTimeout(10000)
            .withSocketTimeout(5000) //read timeout
            .withMaxConnections(50);

    public final static ClientConfiguration sns_publish = new ClientConfiguration()
            .withMaxErrorRetry(2)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(1000)
            .withClientExecutionTimeout(10000)
            .withSocketTimeout(5000) //read timeout
            .withMaxConnections(50);
}
