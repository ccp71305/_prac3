package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.dropwizard.jackson.Jackson;
import lombok.SneakyThrows;

public class CapacityEstimator {
    private static final double SIZE_KILOBYTE = 1024.0;
    private final ObjectMapper objectMapper;

    public CapacityEstimator() {
        this.objectMapper = Jackson.newObjectMapper();

        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.disable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @SneakyThrows
    public int writeCapacity(Object value) {
        String json = objectMapper.writeValueAsString(value);
        double sizeInKiloBytes = ((double) json.length()) / SIZE_KILOBYTE;
        return (int) Math.ceil(sizeInKiloBytes);
    }
}
