package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * CMA definition for a port
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PointDetails {
    private String code;    // UN Location code
    private String name;    // Location name
}
