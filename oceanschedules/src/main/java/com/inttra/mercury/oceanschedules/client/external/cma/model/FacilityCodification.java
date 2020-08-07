package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.Address;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FacilityCodification {
    private CodificationType codificationType;
    private String codification;
}
