package com.inttra.mercury.txtracking.service.elasticsearch;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;

import jakarta.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class ParameterUtil {
    public static final String FIELD_SEPARATOR = ";";

    /**
     * Get first non-blank (not null, not empty, not all spaces) value from MultivaluedMap for the given key
     * Return null if key not found or no non-blank values are found
     * @param queryParams - MultivaluedMap of key value pairs
     * @param key the key whose associated value is to be returned
     * @return The first non-blank value or null
     */
    public static String getFirstNonBlankValueFromQueryParameters(MultivaluedMap<String, String> queryParams, String key) {
        return (key == null || queryParams == null || queryParams.get(key) == null)
                ? null
                : queryParams.get(key)
                .stream()
                .filter(Strings::isNotBlank)
                .findFirst()
                .map(String::trim)
                .orElse(null);
    }

    /**
     * For each non-blank value from List, split value using fieldSeparator
     * Return combined split values as a single unique List of values, or an empty List if no values are found or if List is null
     * @param querySearchValues - List of values to be split
     * @param fieldSeparator Delimiter used to split elements in list
     * @return List of unique non-blank values or an empty List
     */
    public static List<String> splitValues(List<String> querySearchValues, String fieldSeparator) {
        return (querySearchValues == null || querySearchValues.size() == 0 || Strings.isEmpty(fieldSeparator))
                ? Collections.emptyList()
                : querySearchValues
                    .stream()
                    .filter(Strings::isNotBlank)
                    .flatMap(value -> {
                        return Arrays.stream(value.split(fieldSeparator, -1));
                    })
                    .filter(Strings::isNotBlank)
                    .map(String::trim)
                    .distinct()
                    .collect(Collectors.toList());
    }

    /**
     * Get the first non-blank value from MultivaluedMap for the given key.
     * Value is expected to match pattern from provided dateTimeFormatter
     * If key is not found or does not match pattern, then use default Timestamp
     * @param queryParams - MultivaluedMap of key value pairs
     * @param key the key whose associated value is to be returned
     * @param dateTimeFormatter - Datetime formatter used to verify String value
     * @param defaultTimestamp - Default LocalDateTime to be returned if value is invalid or not found
     * @return String value of LocalDateTime with pattern from dateTimeFormatter
     */
    public static String getTimestampFromQueryParameters(MultivaluedMap<String, String> queryParams, String key, DateTimeFormatter dateTimeFormatter, LocalDateTime defaultTimestamp) {
        String timestamp = getFirstNonBlankValueFromQueryParameters(queryParams, key);
        LocalDateTime localDateTime = null;
        try {
            if (StringUtils.isNotBlank(timestamp)) {
                localDateTime = LocalDateTime.parse(timestamp, dateTimeFormatter);
            }
        } catch (Exception e) {
            log.warn("Invalid date {} for key {} - {}", timestamp, key, e.getMessage());
        }
        return ((localDateTime == null) ? defaultTimestamp.format(dateTimeFormatter) : timestamp);
    }

    /**
     * Get the first non-blank value from MultivaluedMap for the given key.
     * Value is expected to an Integer value
     * If key is not found or does not convert to an Integer, then use default Integer value
     * @param key the key whose associated value is to be returned
     * @param queryParams - MultivaluedMap of key value pairs
     * @param defaultInteger - Default Integer to be returned if value is invalid or not found
     * @return int value associated key, or default int value (if key not found or value is not valid int)
     */
    public static int getIntegerFromQueryParameters(MultivaluedMap<String, String> queryParams, String key, int defaultInteger) {
        String intValue = getFirstNonBlankValueFromQueryParameters(queryParams, key);
        try {
            if (StringUtils.isNumeric(intValue)) {
                return Integer.parseInt(intValue);
            }
        } catch (Exception e) {
            log.warn("Invalid Integer {} for key {} - {}", intValue, key, e.getMessage());
        }
        return defaultInteger;
    }

}
