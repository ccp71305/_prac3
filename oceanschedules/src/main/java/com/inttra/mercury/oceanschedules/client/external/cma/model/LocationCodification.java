package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class LocationCodification {
    private CodificationType codificationType;
    private String codification;
}
