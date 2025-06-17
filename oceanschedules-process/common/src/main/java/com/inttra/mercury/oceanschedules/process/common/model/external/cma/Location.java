package com.inttra.mercury.oceanschedules.process.common.model.external.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * CMA definition for a port
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Location {
    private String name;
    private String internalCode;
    private List<LocationCodification> locationCodifications;
    private Facility facility;
}
