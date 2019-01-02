package com.inttra.mercury.oceanschedules.process.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class ObjectMapperUtil {

    public final static String DATE_FORMAT = "yyyy-MM-dd";
    public final static String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_TIME_PATTERN_WITH_MILLISEC = "yyyy-MM-dd HH:mm:ss.SS";

    public final static DateTimeFormatter UTC_DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT).withZone(ZoneOffset.UTC);
    public final static DateTimeFormatter UTC_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT).withZone(ZoneOffset.UTC);
    public final static DateTimeFormatter LOCAL_DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);
    public final static DateTimeFormatter LOCAL_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
    public static final DateTimeFormatter DATE_TIME_WITH_MILLISEC_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN_WITH_MILLISEC);

    public static final String EMPTY_OBJ = "{}";
    private static final ObjectMapper OBJECT_MAPPER = getDefaultMapper();

    public static ObjectMapper getDefaultMapper() {

        ObjectMapper mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        // Default LocalDateTimeDeserializer does not respect @JsonFormat setting on the POJO, so registering the formatter is required here
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATE_TIME_WITH_MILLISEC_FORMATTER));
        mapper.registerModule(javaTimeModule);
        return mapper;
    }

    private static final ObjectWriter writer = OBJECT_MAPPER.writer();
    private static final ObjectWriter prettyWriter = OBJECT_MAPPER.writerWithDefaultPrettyPrinter();

    /**
     * Serialize a given object to JSON string
     */
    public static String toJsonString(Object object) {

        if (Objects.isNull(object)) {
            return EMPTY_OBJ;
        }

        try {
            return writer.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String toJsonStringPretty(Object object) {

        if (Objects.isNull(object)) {
            return EMPTY_OBJ;
        }

        try {
            return prettyWriter.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T fromJsonString(String jsonString, Class<T> type) {
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return OBJECT_MAPPER.readValue(jsonString, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static <T> T fromJsonArrayString(String jsonString, TypeReference<T> type) {
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return OBJECT_MAPPER.readValue(jsonString, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String removeLineBreaks(String content) {
        return content.replaceAll("[\r\n]", "");
    }

    public static String removeLineBreaks(Exception e) {
        return removeLineBreaks(ExceptionUtils.getStackTrace(e));
    }
}
