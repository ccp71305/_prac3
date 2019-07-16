package com.inttra.mercury.oceanschedules.client.external.hamburgsud.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HsPort {
    private String unlocode;
    private String facilityCode;
    private String facilityName;
}
