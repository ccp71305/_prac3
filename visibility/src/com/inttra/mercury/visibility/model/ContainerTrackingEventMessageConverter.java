package com.inttra.mercury.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ContainerTrackingEventMessageConverter implements DynamoDBTypeConverter<String, ContainerTrackingEventMessage> {

    private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingEventMessageConverter.class);

    @Override
    public String convert(ContainerTrackingEventMessage containerTrackingEventMessage) {
        // TODO : jaxb serializer
        return null;
    }

    @Override
    public ContainerTrackingEventMessage unconvert(String messagePayload) {
        logger.debug("container_events message payload: {}", messagePayload);
        // TODO : jaxb deserializer
        return null;
    }


}
