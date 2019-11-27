package com.inttra.mercury.rates.config;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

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
    private List<String> scacs;

}
