package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SNSClient;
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
            messageSender.sendMessage(topicArn, ObjectMapperUtil.toJsonString(events));
        } catch (Exception ex) {
            log.info("SNS_Failed_AFTER_RETRY :" + ObjectMapperUtil.toJsonString(events));
            log.error("Retry error", ex);
        }
    }
}
