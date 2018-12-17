package com.inttra.mercury.aw.uploads.infrastructure.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public final class JsonValidator {
    private final ObjectMapper objectMapper;

    @Inject
    public JsonValidator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public boolean isValidJson(String json) {
        try {
            objectMapper.readTree(json);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
