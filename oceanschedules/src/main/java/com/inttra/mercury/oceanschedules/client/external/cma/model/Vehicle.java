package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Vehicle {
    private String vehiculeType;
    private String vehiculeName;
    private String reference;
    private ReferenceType referenceType;

}
