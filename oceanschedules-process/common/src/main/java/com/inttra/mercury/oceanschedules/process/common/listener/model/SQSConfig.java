package com.inttra.mercury.oceanschedules.process.common.listener.model;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Data
public class SQSConfig {
    @Min(1)
    @Max(10)
    private int messagesPerRead = 10; // Number of messages to read per request
    private int waitInSeconds = 10; // Number os seconds to wait between requests
    private String url; // URL for SQS
    private String dlqUrl; // URL for DLQ SQS
    private int noMessageRetryCount = 0; // Number of times to read SQS without any messages returned
                                         // When <= 0, then retry indefinitely
                                        // When > 0, stop reading SQS after count is reached
    private int noMessageWaitIntervalInSeconds = 60; // Number of second to wait between retries
}
