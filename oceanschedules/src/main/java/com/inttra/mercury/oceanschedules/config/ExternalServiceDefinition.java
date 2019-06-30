package com.inttra.mercury.oceanschedules.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;

/**
 * Defines API endpoints to "external" APIs
 * "External" refers to INTTRA APIs located in AWS platform (aka Mercury Services)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalServiceDefinition {
    @NotNull
    private String name;

    @NotNull
    private String uri;

    @NotNull
    private String method;

    private MultivaluedMap<String, String> queryParams;
    private MultivaluedMap<String, Object> headers;
    private int retry = 2;

    @NotNull
    private List<String> scacs;

}
