package com.inttra.mercury.booking.common.event;

import com.google.inject.Inject;
import com.inttra.mercury.booking.common.messaging.SNSClient;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SNSEventPublisher implements EventPublisher {

    private final String topicArn;
    private final SNSClient messageSender;

    @Inject
    public SNSEventPublisher(AppianWayConfig appianWayConfig, SNSClient snsClient) {
        this.topicArn = appianWayConfig.getSnsTopicARN();
        this.messageSender = snsClient;
    }

    @Override
    public void publishEvent(List<Event> events) {
        try {
            messageSender.sendMessage(topicArn, Json.toJsonString(events));
        } catch (Exception ex) {
            log.error("Exception while publishing event :",ex);
            log.error("SNS_Failed_AFTER_RETRY :" + Json.toJsonString(events));
        }
    }
}
