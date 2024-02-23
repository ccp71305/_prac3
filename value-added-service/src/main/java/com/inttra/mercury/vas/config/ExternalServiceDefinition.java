package com.inttra.mercury.vas.config;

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
    private int connectTimeout = 15000;

    @Valid
    @NotNull
    private int readTimeout = 15000;

    @Valid
    @NotNull
    private int retries = 1;

    private Map<String, String> queryParams;
    private Map<String, Object> headers;
    private Set<String> scacs;
    private String userId;
    private String password;
    private int cacheTimeout;

}
