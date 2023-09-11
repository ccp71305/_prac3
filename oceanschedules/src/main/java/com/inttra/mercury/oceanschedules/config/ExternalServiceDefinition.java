package com.inttra.mercury.oceanschedules.config;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Defines API endpoints to "external" APIs
 * "External" refers to INTTRA APIs located in AWS platform (aka Mercury Services)
 */
@Data
public class ExternalServiceDefinition {
    private String name;
    private String uri;
    private String method;
    private Map<String, String> queryParams;
    private Map<String, String> headers;
    private int retry = 2;
    private List<String> scacs;
    private int cacheExpiryMinutes;
    private boolean useCacheControlHeader =false;
}
