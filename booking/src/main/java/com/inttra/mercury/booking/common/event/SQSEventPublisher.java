package com.inttra.mercury.booking.common.event;

import com.amazonaws.services.sqs.AmazonSQS;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SQSEventPublisher implements EventPublisher {

    private final String queueUrl;
    private final SQSClient sqsSender;

    public SQSEventPublisher(String queueUrl, AmazonSQS sqsClient) {
        this.queueUrl = queueUrl;
        this.sqsSender = new SQSClient(sqsClient);
    }

    @Override
    public void publishEvent(List<Event> events) {
        sqsSender.sendMessage(queueUrl, Json.toJsonString(events));
    }
}
