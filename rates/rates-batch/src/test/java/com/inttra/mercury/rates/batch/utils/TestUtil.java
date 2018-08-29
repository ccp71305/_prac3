package com.inttra.mercury.rates.batch.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.dropwizard.jackson.Jackson;
import lombok.SneakyThrows;

import java.io.File;
import java.io.IOException;

public class TestUtil {
    private final static ObjectMapper JSON_MAPPER = Jackson.newObjectMapper();

    @SneakyThrows(IOException.class)
    public static JsonNode toTree(String json) {
        return JSON_MAPPER.readTree(json);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromJson(String json, Class<T> classOfT) {
        return JSON_MAPPER.readValue(json, classOfT);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromJson(String json, TypeReference<T> type) {
        return JSON_MAPPER.readValue(json, type);
    }

    @SneakyThrows(IOException.class)
    public static String toJson(Object o) {
        return JSON_MAPPER.writeValueAsString(o);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromJson(File file, Class<T> classOfT) {
        return JSON_MAPPER.readValue(file, classOfT);
    }
}
