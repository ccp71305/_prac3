package com.inttra.mercury.oceanschedules.process.common.config;

import com.amazonaws.ClientConfiguration;

public class AWSClientConfiguration {
    public final static ClientConfiguration s3_read_put_copy = new ClientConfiguration()
            .withMaxErrorRetry(0)
            .withConnectionTimeout(60 * 1000) // one minute connection timeout
            .withClientExecutionTimeout(60 * 1000 * 5) // same as read time out
            .withSocketTimeout(60 * 1000 * 5) //read timeout
            .withMaxConnections(100);

    public final static ClientConfiguration sns_publish = new ClientConfiguration()
            .withMaxErrorRetry(0)
            .withConnectionTimeout(1000)
            .withClientExecutionTimeout(10000)
            .withSocketTimeout(5000) //read timeout
            .withMaxConnections(50);

    public final static ClientConfiguration sqs_listener = new ClientConfiguration()
            .withMaxErrorRetry(0)
            .withConnectionTimeout(1000)
            .withMaxConnections(50);

    public final static ClientConfiguration sqs_sender = new ClientConfiguration()
            .withMaxErrorRetry(0)
            .withConnectionTimeout(1000)
            .withClientExecutionTimeout(10000)
            .withSocketTimeout(5000) //read timeout
            .withMaxConnections(50);
}
