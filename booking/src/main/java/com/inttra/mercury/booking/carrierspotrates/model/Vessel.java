package com.inttra.mercury.booking.carrierspotrates.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Vessel {
    private String offerId;
    private String productCode;
    private String code;
    private String name;
    private String longName;
    private String flagCode;
    private String flagName;
    private String imoNumber;
    private String buildYear;
    private String callSign;
    private long capacityTEU;
    private String vesselClass;
}
