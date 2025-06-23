package com.inttra.mercury.oceanschedules.process.common.model.external.swire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SwireRequestValues {
    private String mode;
    private String delivery;
    private String origin;
    private String fromdate;
    private String todate;
}