package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class ContainerEventSubmissionConverter implements DynamoDBTypeConverter<String, ContainerEventSubmission> {
    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convert(ContainerEventSubmission containerEventSubmission) {
        try {
            return OBJECT_MAPPER.writeValueAsString(containerEventSubmission);
        } catch (IOException e) {
            log.error("Failed to serialize Container Event Submission {} due to {}", containerEventSubmission, e.getMessage());
            throw new RuntimeException("Error serializing Container Event Submission to JSON: " + containerEventSubmission, e);
        }
    }

    @Override
    public ContainerEventSubmission unconvert(String messagePayload) {
        try {
            return OBJECT_MAPPER.readValue(messagePayload, ContainerEventSubmission.class);
        } catch (IOException e) {
            log.error("Failed to deserialize JSON {} due to {}", messagePayload, e.getMessage(), e);
            throw new RuntimeException("Error deserializing JSON: " + messagePayload, e);
        }
    }

}
