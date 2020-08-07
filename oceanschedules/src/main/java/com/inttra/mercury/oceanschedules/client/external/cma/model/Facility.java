package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Facility {
    private String name;
    private String facilityType;
    private String internalCode;
    private List<FacilityCodification> facilityCodifications;
}
