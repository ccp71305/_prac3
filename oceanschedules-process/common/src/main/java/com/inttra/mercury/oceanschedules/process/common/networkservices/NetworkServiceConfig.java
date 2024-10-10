package com.inttra.mercury.oceanschedules.process.common.networkservices;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NetworkServiceConfig {

    @JsonProperty
    @NotNull
    private String networkBaseUrl;

    @JsonProperty
    @NotNull
    private String authEndpointUrl;

    @JsonProperty
    @NotNull
    private String clientId;

    @JsonProperty
    @NotNull
    private String clientSecret;

    @JsonProperty
    @NotNull
    private Map<String, String> servicePaths;

}
