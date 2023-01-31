package com.inttra.mercury.oceanschedules.process.common.model.external.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransportLeg {
    private String departureDateTime;
    private String arrivalDateTime;
    private Transport transport;
    private LegFacilities facilities;
}
