package com.inttra.mercury.txtracking.service.elasticsearch;

import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

}
