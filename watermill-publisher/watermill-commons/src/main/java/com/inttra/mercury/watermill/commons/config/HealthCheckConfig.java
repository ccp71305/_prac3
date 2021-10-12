package com.inttra.mercury.watermill.commons.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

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
