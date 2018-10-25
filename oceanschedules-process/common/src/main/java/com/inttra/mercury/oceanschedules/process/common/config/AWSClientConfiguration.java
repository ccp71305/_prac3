package com.inttra.mercury.oceanschedules.process.common.config;

import com.amazonaws.ClientConfiguration;

public class AWSClientConfiguration {
    public final static ClientConfiguration s3_read_put_copy = new ClientConfiguration()
            .withMaxErrorRetry(0)
            .withConnectionTimeout(30000)
            .withClientExecutionTimeout(30000)
            .withSocketTimeout(30000) //read timeout
            .withMaxConnections(50);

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
