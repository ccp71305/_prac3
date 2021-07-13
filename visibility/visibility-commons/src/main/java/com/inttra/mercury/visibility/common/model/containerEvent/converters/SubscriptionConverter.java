package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class SubscriptionConverter implements DynamoDBTypeConverter<String, Subscription> {
    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convert(Subscription subscription) {
        try {
            return OBJECT_MAPPER.writeValueAsString(subscription);
        } catch (IOException e) {
            log.error("Failed to serialize Container Event Submission {} due to {}", subscription, e.getMessage());
            throw new RuntimeException("Error serializing Container Event Submission to JSON: " + subscription, e);
        }
    }

    @Override
    public Subscription unconvert(String messagePayload) {
        try {
            return OBJECT_MAPPER.readValue(messagePayload, Subscription.class);
        } catch (IOException e) {
            log.error("Failed to deserialize JSON {} due to {}", messagePayload, e.getMessage(), e);
            throw new RuntimeException("Error deserializing JSON: " + messagePayload, e);
        }
    }

}

