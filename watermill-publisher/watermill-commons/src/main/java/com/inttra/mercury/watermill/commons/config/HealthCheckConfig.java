package com.inttra.mercury.watermill.commons.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;

@Getter
@Setter
public class HealthCheckConfig {
    @JsonProperty
    @NotNull
    @Digits(integer = 2, fraction = 2)
    private Double errorRateThreshold;

    @JsonProperty
    @NotEmpty
    private String networkServiceHealthCheckUrl;
}
