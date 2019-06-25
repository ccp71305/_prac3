package com.inttra.mercury.oceanschedules.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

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

    private Map<String, Object> queryParams;
    private Map<String, String> headers;
    private int retry = 2;

    @NotNull
    private List<String> scacs;

}
