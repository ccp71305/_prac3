package com.inttra.mercury.oceanschedules.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class SharedUtil {
    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .registerModule(new JavaTimeModule());
    public static final String EMPTY_OBJ = "{}";
    public static final String SLASH = "/";

    public static String joinWithSlash(String source, String appendedValue) {
        if (!source.endsWith(SLASH)) {
            source = source + SLASH;
        }
        return source + appendedValue;
    }

    public static <T> T getValueFromMap(String key, Map<String, Object> map) {
        return (T) map.get(key);
    }

    /**
     * Convert String date to LocalDateTime
     * @param dateType Type of date to be parsed
     * @param dateValue Date value to be parsed
     * @param formatter DateTimeFormatter used to format string into LocalDateTime
     * @return LocalDateTime
     */
    public static LocalDateTime parseDate(String dateType, String dateValue, DateTimeFormatter formatter) {
        if (Strings.isNullOrEmpty(dateValue)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateValue, formatter);
        } catch (Exception e) {
            log.warn("Could not parse date type \"{}\" due to {}", dateType, e.getMessage());
            return null;
        }
    }

    /**
     * Calculates duration as END_DATE - START_DATE + 1, in days
     * @param startDate - LocalDateTime representing a start date
     * @param endDate - LocalDateTime representing a end date
     * @return int - number of days traveled from start date to end date
     */
    public static int durationInDays(LocalDateTime startDate, LocalDateTime endDate ) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return (int) Duration.between(startDate.toLocalDate().atStartOfDay(), endDate.toLocalDate().atStartOfDay()).plusDays(1).toDays();
    }

    /**
     * Convert String to an Integer
     * @param intValue Type of date to be parsed
     * @return Integer or null
     */
    public static Integer stringToInteger(String intValue) {
        if (Strings.isNullOrEmpty(intValue)) {
            return null;
        }
        try {
            return Integer.valueOf(intValue);
        } catch (Exception e) {
            return null;
        }
    }

    public static String toJsonString(Object object) throws UncheckedIOException {
        if (Objects.isNull(object)) {
            return EMPTY_OBJ;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static <T> T fromJsonString(String jsonString, Class<T> type) throws IllegalArgumentException, UncheckedIOException{
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return OBJECT_MAPPER.readValue(jsonString, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static <T> T fromJsonString(String jsonString, TypeReference<T> type) throws IllegalArgumentException, UncheckedIOException {
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return OBJECT_MAPPER.readValue(jsonString, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
