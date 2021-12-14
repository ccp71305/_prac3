package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.messaging.model.MetaData;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MetaDataConverter implements DynamoDBTypeConverter<String, MetaData> {
    @Override
    public String convert(MetaData metaData) {
        try {
            return metaData.toJsonString();
        } catch (Exception e) {
            log.error("Failed to serialize Container Event Submission {} due to {}", metaData, e.getMessage());
            throw new RuntimeException("Error serializing Container Event Submission to JSON: " + metaData, e);
        }
    }

    @Override
    public MetaData unconvert(String messagePayload) {
        try {
            return MetaData.parseJson(messagePayload);
        } catch (Exception e) {
            log.error("Failed to deserialize JSON {} due to {}", messagePayload, e.getMessage(), e);
            throw new RuntimeException("Error deserializing JSON: " + messagePayload, e);
        }
    }

}

