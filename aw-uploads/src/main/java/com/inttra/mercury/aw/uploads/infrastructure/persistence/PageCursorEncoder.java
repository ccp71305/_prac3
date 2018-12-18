package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public final class PageCursorEncoder {
    private final ObjectMapper objectMapper;

    PageCursorEncoder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String encode(Map<String, AttributeValue> exclusiveStartKey) {
        try {
            String json = objectMapper.writeValueAsString(exclusiveStartKey);
            return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new RuntimeException("Could not encode the page cursor properly", ex);
        }
    }

    public Map<String, AttributeValue> decode(String cursor) {
        try {
            String json = new String(Base64.getDecoder().decode(cursor), StandardCharsets.UTF_8);
            return objectMapper.readValue(json, new TypeReference<Map<String, AttributeValue>>() {
            });
        } catch (Exception ex) {
            throw new RuntimeException("Could not decode the page cursor properly", ex);
        }
    }
}
