package com.inttra.mercury.visibility.lambda;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonWebServiceRequest;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HandlerSupport {
    public static final List<String> PREFIX = List.of(
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "a", "b", "c", "d", "e", "f"
    );
    public static final List<String> PREFIX_LIST =
            PREFIX.stream()
                    .flatMap(firstChar -> PREFIX.stream().map(secondChar -> ContainerEvent.PRIMARY_KEY_PREFIX + firstChar + secondChar))
                    .collect(Collectors.toList());
    public static final int AWS_CLIENT_MAX_RETRY = 3;
    public static final String PENDING_SQS_URL = "pendingSqsUrl";

    public static String getPendingSqsUrl() {
        return getenv(PENDING_SQS_URL, x -> x);
    }

    public static AmazonSQS newSQSClient() {
        RetryPolicy retryPolicy = new RetryPolicy(new RetryPolicy.RetryCondition() {
            @Override
            public boolean shouldRetry(AmazonWebServiceRequest amazonWebServiceRequest, AmazonClientException e, int i) {
                return true;
            }},
                new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
                3,
                false);

        ClientConfiguration s3_read_put_copy = new ClientConfiguration()
                .withMaxErrorRetry(3)
                .withRetryPolicy(retryPolicy)
                .withConnectionTimeout(1000)
                .withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);

        return AmazonSQSClientBuilder.standard()
                .withClientConfiguration(s3_read_put_copy)
                .build();
    }

    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (value != null && value.trim().length() > 0) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

}
