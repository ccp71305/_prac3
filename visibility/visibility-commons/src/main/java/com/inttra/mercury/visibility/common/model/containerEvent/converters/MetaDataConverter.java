package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.messaging.model.MetaData;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class MetaDataConverter implements DynamoDBTypeConverter<String, MetaData> {
    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convert(MetaData metaData) {
        try {
            return OBJECT_MAPPER.writeValueAsString(metaData);
        } catch (IOException e) {
            log.error("Failed to serialize Container Event Submission {} due to {}", metaData, e.getMessage());
            throw new RuntimeException("Error serializing Container Event Submission to JSON: " + metaData, e);
        }
    }

    @Override
    public MetaData unconvert(String messagePayload) {
        try {
            return OBJECT_MAPPER.readValue(messagePayload, MetaData.class);
        } catch (IOException e) {
            log.error("Failed to deserialize JSON {} due to {}", messagePayload, e.getMessage(), e);
            throw new RuntimeException("Error deserializing JSON: " + messagePayload, e);
        }
    }

}

