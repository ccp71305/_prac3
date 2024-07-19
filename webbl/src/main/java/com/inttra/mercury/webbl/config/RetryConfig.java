package com.inttra.mercury.webbl.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RetryConfig {

    @JsonProperty
    @NotNull
    private Integer retryIntervalInMinutes;

    @JsonProperty
    @NotNull
    private Integer firstRetryGapInMinutes;

    @JsonProperty
    @NotNull
    private Integer secondRetryGapInMinutes;

    @JsonProperty
    @NotNull
    private Integer thirdRetryGapInMinutes;

    @JsonProperty
    @NotNull
    private Integer fourthRetryGapInMinutes;

    @JsonProperty
    @NotNull
    private Integer lastRetryGapInDays;
}
