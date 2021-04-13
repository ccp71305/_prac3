package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class GISOutboundDetailsConverter implements DynamoDBTypeConverter<String, GISOutboundDetails> {
    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convert(GISOutboundDetails gisOutboundDetails) {
        try {
            return OBJECT_MAPPER.writeValueAsString(gisOutboundDetails);
        } catch (IOException e) {
            log.error("Failed to serialize GIS Outbound Details {} due to {}", gisOutboundDetails, e.getMessage());
            throw new RuntimeException("Error serializing GIS Outbound Details to JSON: " + gisOutboundDetails, e);
        }
    }

    @Override
    public GISOutboundDetails unconvert(String messagePayload) {
        try {
            return OBJECT_MAPPER.readValue(messagePayload, GISOutboundDetails.class);
        } catch (IOException e) {
            log.error("Failed to deserialize JSON {} due to {}", messagePayload, e.getMessage(), e);
            throw new RuntimeException("Error deserializing JSON: " + messagePayload, e);
        }
    }

}

