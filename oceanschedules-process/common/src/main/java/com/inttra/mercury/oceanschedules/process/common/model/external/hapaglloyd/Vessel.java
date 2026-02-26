package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Vessel {
    private String vesselIMONumber;
    private String name;
    private String flag;
    private String callSign;
    private String operatorCarrierCode;
    private String operatorCarrierCodeListProvider;
}
