package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Port termail details
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class TerminalDetails {
    private String code;        // Terminal Port code (internal to CMA?)
    private String name;        // Terminal Name
}
