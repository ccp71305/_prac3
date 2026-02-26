package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Facility {
    private String facilityCode;
    private String facilityCodeListProvider;
}
