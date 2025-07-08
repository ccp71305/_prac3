package com.inttra.mercury.oceanschedules.collector.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EvergreenAuthServiceDefinition {
    private String tokenUrl;

    @JsonProperty("authorization")
    private String authorization;
}
