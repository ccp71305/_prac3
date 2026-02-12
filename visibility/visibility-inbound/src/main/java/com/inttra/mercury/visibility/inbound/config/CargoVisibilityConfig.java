package com.inttra.mercury.visibility.inbound.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CargoVisibilityConfig {
    @JsonProperty
    @NotNull
    private String cargoVisibilitySubscriptionQueue;
}
