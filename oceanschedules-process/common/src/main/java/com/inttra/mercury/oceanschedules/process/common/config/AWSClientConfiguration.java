package com.inttra.mercury.oceanschedules.process.common.config;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonWebServiceRequest;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AWSClientConfiguration {
    private static class CustomRetryCondition implements RetryPolicy.RetryCondition {
        @Override
        public boolean shouldRetry(AmazonWebServiceRequest amazonWebServiceRequest, AmazonClientException e, int i) {
            log.error(String.format("Failed calling %s, attempt #%s", amazonWebServiceRequest, i), e.getMessage());
            return true;
        }
    }

    private final static RetryPolicy retryPolicy = new RetryPolicy(new CustomRetryCondition(),
            new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
            3,
            false);

    public final static ClientConfiguration s3_read_put_copy = new ClientConfiguration()
            .withMaxErrorRetry(3)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(5 * 1000) // 5 second connection timeout
            .withClientExecutionTimeout(60 * 1000 * 5) // same as read time out
            .withSocketTimeout(60 * 1000 * 5) //read timeout
            .withMaxConnections(100);

    public final static ClientConfiguration sns_publish = new ClientConfiguration()
            .withMaxErrorRetry(3)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(1000)
            .withClientExecutionTimeout(10000)
            .withSocketTimeout(5000) //read timeout
            .withMaxConnections(50);

    public final static ClientConfiguration sqs_listener = new ClientConfiguration()
            .withMaxErrorRetry(3)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(1000)
            .withMaxConnections(50);

    public final static ClientConfiguration sqs_sender = new ClientConfiguration()
            .withMaxErrorRetry(3)
            .withRetryPolicy(retryPolicy)
            .withConnectionTimeout(1000)
            .withClientExecutionTimeout(10000)
            .withSocketTimeout(5000) //read timeout
            .withMaxConnections(50);
}
