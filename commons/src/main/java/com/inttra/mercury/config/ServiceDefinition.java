package com.inttra.mercury.config;

import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ServiceDefinition {

    @NotNull
    private String name;
    @NotNull
    private String uri;
    
    private String clientId;
    
    private String clientSecret;
    
    public ServiceDefinition(String name, String uri) {
    	this.name = name;
    	this.uri = uri;
    }
}
