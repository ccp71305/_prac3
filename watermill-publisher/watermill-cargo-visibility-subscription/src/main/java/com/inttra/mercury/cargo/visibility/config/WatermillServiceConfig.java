package com.inttra.mercury.cargo.visibility.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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

