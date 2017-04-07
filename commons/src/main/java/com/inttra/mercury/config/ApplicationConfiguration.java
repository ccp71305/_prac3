package com.inttra.mercury.config;

import lombok.Data;

/**
 * Server YAML
 */
@Data
public class ApplicationConfiguration {

    private String environment;
    private String type;
    private String applicationContextPath;
    private String adminContextPath;
    private String connector;
    private String http;
    private String port;

}
