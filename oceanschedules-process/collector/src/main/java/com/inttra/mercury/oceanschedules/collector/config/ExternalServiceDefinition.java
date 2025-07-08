package com.inttra.mercury.oceanschedules.collector.config;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Defines API endpoints to "external" APIs
 * "External" refers to non-INTTRA APIs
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
    private ThrottlingConfig throttlingConfig;
    private MscAuthServiceDefinition mscAuthServiceDefinition;
    private ZimAuthServiceDefinition zimAuthServiceDefinition;
    private int jobIntervalMinutes;
    private EvergreenAuthServiceDefinition evergreenAuthServiceDefinition;
}
