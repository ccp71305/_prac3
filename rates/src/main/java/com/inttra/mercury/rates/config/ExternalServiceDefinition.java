package com.inttra.mercury.rates.config;

import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;

@Data
public class ExternalServiceDefinition {
    @Valid
    @NotNull
    private String name;

    @Valid
    @NotNull
    private String uri;

    @Valid
    @NotNull
    private String method;

    @Valid
    @NotNull
    private int connectTimeout;

    @Valid
    @NotNull
    private int readTimeout;

    @Valid
    @NotNull
    private int retries = 3;

    private Map<String, String> queryParams;
    private Map<String, String> headers;
    private Set<String> scacs;

}
