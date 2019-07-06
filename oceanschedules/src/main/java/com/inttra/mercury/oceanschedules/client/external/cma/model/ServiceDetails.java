package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Service details assigned to a Vessel-Voyage
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ServiceDetails {
    private String code;            // Service Code
    private String name;            // Service name
    private String internalCode;    // Unknown
}
