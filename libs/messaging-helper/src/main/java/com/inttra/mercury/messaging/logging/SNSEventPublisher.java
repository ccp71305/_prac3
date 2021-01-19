package com.inttra.mercury.messaging.logging;

import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.sns.MessageSender;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.messaging.util.Json;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SNSEventPublisher implements EventPublisher {

    private final String topicArn;
    private final MessageSender messageSender;

    public SNSEventPublisher(String topicArn, SNSClient snsClient) {
        this.topicArn = topicArn;
        this.messageSender = snsClient;
    }

    @Override
    public void publishEvent(List<Event> events) {
        try {
            messageSender.sendMessage(topicArn, Json.toJsonString(events));
        } catch (Exception ex) {
            log.info("SNS_Failed_AFTER_RETRY :" + Json.toJsonString(events));
        }
    }
}

