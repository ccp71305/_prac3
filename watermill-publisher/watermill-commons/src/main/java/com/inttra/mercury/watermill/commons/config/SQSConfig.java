package com.inttra.mercury.watermill.commons.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class SQSConfig {

    @JsonProperty
    @NotNull
    private String queueUrl;

    @JsonProperty
    private int waitTimeSeconds;

    @JsonProperty
    private int maxNumberOfMessages;
}
