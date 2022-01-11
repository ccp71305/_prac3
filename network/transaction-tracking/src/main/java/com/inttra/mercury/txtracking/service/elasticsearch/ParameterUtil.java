package com.inttra.mercury.txtracking.service.elasticsearch;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class ParameterUtil {
    public static String getFirstNonNullValueFromQueryParameters(String key, MultivaluedMap<String, String> queryParams) {
        return (queryParams == null)
                ? ""
                : queryParams.entrySet()
                .stream()
                .filter(entry -> key.equalsIgnoreCase(entry.getKey()))
                .map(entry -> {
                    List<String> values = entry.getValue();
                    if (values != null) {
                        return values.stream()
                                .filter(Objects::nonNull)
                                .findFirst()
                                .orElse(null);
                    } else {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    public static Set<String> getNonNullValuesFromQueryParameters(String key, MultivaluedMap<String, String> queryParams) {
        return queryParams.entrySet()
                .stream()
                .filter(entry -> key.equalsIgnoreCase(entry.getKey()))
                .flatMap(entry -> {
                    List<String> values = entry.getValue();
                    if (values != null) {
                        return values.stream();
                    } else {
                        return Stream.empty();
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public static String getTimestampFromQueryParameters(MultivaluedMap<String, String> queryParams, String timestampKey, DateTimeFormatter dateTimeFormatter, LocalDateTime defaultTimestamp) {
        String timestamp = getFirstNonNullValueFromQueryParameters(timestampKey, queryParams);
        LocalDateTime localDateTime = null;
        try {
            if (StringUtils.isNotBlank(timestamp)) {
                localDateTime = LocalDateTime.parse(timestamp, dateTimeFormatter);
            }
        } catch (Exception e) {
            log.warn("Invalid date {} for key {} - {}", timestamp, timestampKey, e.getMessage());
        }
        return ((localDateTime == null) ? defaultTimestamp.format(dateTimeFormatter) : timestamp);
    }

    public static int getIntegerFromQueryParameters(MultivaluedMap<String, String> queryParams, String key, int defaultInteger) {
        String intValue = getFirstNonNullValueFromQueryParameters(key, queryParams);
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
