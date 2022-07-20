package com.inttra.mercury.booking.cargoscreen.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Date;
import java.util.Objects;

public class SNSMapper {
    public static class LongDateDeserializer extends StdDeserializer<Date> {
        public LongDateDeserializer() {
            this(null);
        }
        public LongDateDeserializer(Class<Date> clazz) {
            super(clazz);
        }

        @Override
        public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            int currentTokenId = p.getCurrentTokenId();
            switch (currentTokenId) {
                case JsonTokenId.ID_NUMBER_INT:
                    return new Date(Long.parseLong(p.getText()));
                case JsonTokenId.ID_NUMBER_FLOAT:
                    return new Date(Double.valueOf(p.getText()).longValue());
                default:
                    return null;
            }
        }
    }

    public static ObjectMapper getObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Date.class, new LongDateDeserializer());
        objectMapper.registerModule(module);
        JodaModule jodaModule = new JodaModule();
        objectMapper.registerModule(jodaModule);
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        objectMapper.registerModule(javaTimeModule);
        return objectMapper;
    }

    public static final ObjectMapper SNS_OBJECT_MAPPER = getObjectMapper();

    public static <T> T fromJsonString(String jsonString, Class<T> type) {
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return SNS_OBJECT_MAPPER.readValue(jsonString, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
