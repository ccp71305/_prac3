package com.inttra.mercury.oceanschedules.process.common.model.external.hmm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Vessel {
    private Integer vesselSequence;
    private String vesselName;
    private String lloydRegisterNo;
    private String vesselCode;
    private String voyageNumber;
    private String vesselLoop;
    private String loadPort;
    private String loadPortCode;
    private String dischargePort;
    private String dischargePortCode;
    private String vesselDepartureDate;
    private String vesselArrivalDate;
}
