package com.inttra.mercury.oceanschedules.process.common.model.external.evergreen;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ServicePartners {
    @JsonProperty("carrierServiceCode")
    private String carrierServiceCode;
    @JsonProperty("carrierExportVoyageNumber")
    private String carrierExportVoyageNumber;
}
