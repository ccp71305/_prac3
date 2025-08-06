package com.inttra.mercury.oceanschedules.process.common.model.external.neptune;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NeptuneRequestValues {
    private String mode;
    private String service;
    private String vessel;
    private String origin;
    private String delivery;
    private String fromdate;
    private String todate;
    private String type;

}