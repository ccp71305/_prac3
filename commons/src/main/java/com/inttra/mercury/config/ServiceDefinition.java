package com.inttra.mercury.config;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ServiceDefinition {

    @NotNull
    private final String name;
    @NotNull
    private final String uri;
    
    private String clientId;
    
    private String clientSecret;
}
