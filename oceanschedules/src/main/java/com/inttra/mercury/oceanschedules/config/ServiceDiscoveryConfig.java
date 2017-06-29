package com.inttra.mercury.oceanschedules.config;

import lombok.Data;

import java.util.Map;

/**
 * rest contract object holding rest api details
 *
 */
@Data
public class ServiceDiscoveryConfig {

    private String type;
    private String owner;
    private String method;
    private String protocol;
    private String domain;
    private String port;
    private String baseUri;
    private String path;
    private Map<String, String> queryParams;
    private Map<String, String> headers;
    private boolean authorizationRequired;
    private Object payload;
    private Map<String, String> scacCodeMapping;
}
