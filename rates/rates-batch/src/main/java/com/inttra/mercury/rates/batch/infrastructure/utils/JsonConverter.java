package com.inttra.mercury.rates.batch.infrastructure.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public final class JsonConverter {
    private final ObjectMapper objectMapper;

    @Inject
    public JsonConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException("Unable to convert to json: " + object, ex);
        } catch (Exception ex) {
            throw new RuntimeException("Unable to send command to queue", ex);
        }
    }
}
