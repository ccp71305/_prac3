package com.inttra.mercury.config;

import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class ServiceDefinition implements Serializable {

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
