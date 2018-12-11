package com.inttra.mercury.cfast.batch.infrastructure;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.appianway.event.EventPublisher;
import com.inttra.mercury.cfast.batch.infrastructure.configs.AppianWayConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class SNSEventPublisher implements EventPublisher {
    private final String topicArn;
    private final ObjectMapper objectMapper;
    private final AmazonSNS messageSender;

    @Inject
    public SNSEventPublisher(AppianWayConfig appianWayConfig, ObjectMapper objectMapper, AmazonSNS amazonSNS) {
        this.topicArn = appianWayConfig.getSnsTopicARN();
        this.objectMapper = objectMapper;
        this.messageSender = amazonSNS;
    }

    @Override
    public void publishEvent(List<Event> events) {
        try {
            PublishRequest publishRequest = new PublishRequest();
            publishRequest.setTopicArn(topicArn);
            publishRequest.setMessage(objectMapper.writeValueAsString(events));
            messageSender.publish(publishRequest);
        } catch (Exception ex) {
            log.error("Error sending sns event:" + events, ex);
        }
    }
}
