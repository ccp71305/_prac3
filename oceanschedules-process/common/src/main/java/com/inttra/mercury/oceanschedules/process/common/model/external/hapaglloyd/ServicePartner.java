package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServicePartner {
    private String carrierCode;
    private String carrierCodeListProvider;
    private String carrierServiceName;
    private String carrierServiceCode;
    private String carrierImportVoyageNumber;
    private String carrierExportVoyageNumber;
}
