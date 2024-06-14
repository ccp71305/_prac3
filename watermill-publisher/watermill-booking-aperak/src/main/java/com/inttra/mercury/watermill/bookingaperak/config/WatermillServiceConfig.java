package com.inttra.mercury.watermill.bookingaperak.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WatermillServiceConfig {
    @JsonProperty
    @NotNull
    private String userIdKey;

    @JsonProperty
    @NotNull
    private String passwordKey;

    @JsonProperty
    @NotNull
    private String tenant;

    @JsonProperty
    @NotNull
    private String host;

    @JsonProperty
    @NotNull
    private int port;
}

