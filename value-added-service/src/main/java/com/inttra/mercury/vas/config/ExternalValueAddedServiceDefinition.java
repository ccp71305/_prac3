package com.inttra.mercury.vas.config;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;

@Data
public class ExternalValueAddedServiceDefinition {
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
    private String userId;

    @Valid
    @NotNull
    private String password;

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

}
