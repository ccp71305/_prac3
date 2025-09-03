package com.inttra.mercury.externalservice.module;

import io.dropwizard.core.Configuration;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalServiceConfiguration {

    /**
     * WSDL URL for the EORI validation service.
     */
    @NotEmpty
    @JsonProperty
    private String eoriUrl;

    /**
     * Expiration time for EORI cache in minutes.
     */
    @JsonProperty
    private int eoriCacheExpirationMinutes;

    /**
     * Connection timeout in milliseconds for the SOAP client.
     */
    @JsonProperty
    private int connectTimeoutMs;

    /**
     * Request timeout in milliseconds for the SOAP client.
     */
    @JsonProperty
    private int requestTimeoutMs;
}
