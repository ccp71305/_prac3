package com.inttra.mercury.oceanschedules.client.external.hamburgsud.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HsRouting {
    private int commercialTransitTime;
    private int totalTransitTime;
    private int idleTime;
}
