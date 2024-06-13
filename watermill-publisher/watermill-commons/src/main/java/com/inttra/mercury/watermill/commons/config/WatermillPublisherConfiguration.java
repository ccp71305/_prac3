package com.inttra.mercury.watermill.commons.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class WatermillPublisherConfiguration {
    @JsonProperty
    @NotNull
    @Valid
    private HealthCheckConfig healthCheckConfig;

    @JsonProperty
    @NotNull
    private WatermillServiceConfig watermillServiceConfig;

    @JsonProperty
    @NotNull
    private int listenerThreads;
}