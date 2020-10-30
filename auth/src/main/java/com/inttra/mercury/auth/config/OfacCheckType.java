package com.inttra.mercury.auth.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum OfacCheckType {
    @JsonProperty("ACCUITY")
    ACCUITY("ACCUITY"),
    @JsonProperty("RPS")
    RPS("RPS");

    private final String checkType;

    OfacCheckType(String checkType) {
        this.checkType = checkType;
    }

    private static Map<String, OfacCheckType> FORMAT_MAP = Stream
            .of(OfacCheckType.values())
            .collect(Collectors.toMap(s -> s.checkType, Function.identity()));

    @JsonCreator // This is the factory method and must be static
    public static OfacCheckType fromString(String string) {
        return Optional
                .ofNullable(FORMAT_MAP.get(string))
                .orElseThrow(() -> new IllegalArgumentException(string));
    }
}
