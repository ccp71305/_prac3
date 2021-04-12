package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class ContainerEventEnrichedPropertiesConverter implements DynamoDBTypeConverter<String, ContainerEventEnrichedProperties> {
    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convert(ContainerEventEnrichedProperties containerEventEnrichedProperties) {
        try {
            return OBJECT_MAPPER.writeValueAsString(containerEventEnrichedProperties);
        } catch (IOException e) {
            log.error("Failed to serialize Container Event Enriched Properties {} due to {}", containerEventEnrichedProperties, e.getMessage());
            throw new RuntimeException("Error serializing Container Event Enriched Properties to JSON: " + containerEventEnrichedProperties, e);
        }
    }

    @Override
    public ContainerEventEnrichedProperties unconvert(String messagePayload) {
        try {
            return OBJECT_MAPPER.readValue(messagePayload, ContainerEventEnrichedProperties.class);
        } catch (IOException e) {
            log.error("Failed to deserialize JSON {} due to {}", messagePayload, e.getMessage());
            throw new RuntimeException("Error deserializing JSON: " + messagePayload, e);
        }
    }

}
