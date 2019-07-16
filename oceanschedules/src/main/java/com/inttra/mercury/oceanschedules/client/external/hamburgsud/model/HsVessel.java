package com.inttra.mercury.oceanschedules.client.external.hamburgsud.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HsVessel {
    private String name;
    private String imo;
    private String voyage;
}
