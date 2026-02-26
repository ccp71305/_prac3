package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Transport {
    private String modeOfTransport;
    private List<ServicePartner> servicePartners;
    private String universalServiceReference;
    private Vessel vessel;
}
