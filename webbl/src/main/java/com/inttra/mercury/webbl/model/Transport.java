package com.inttra.mercury.webbl.model;


import com.inttra.mercury.webbl.model.types.TransportMeansType;
import com.inttra.mercury.webbl.model.types.TransportModeType;
import com.inttra.mercury.webbl.model.types.TransportStageType;
import lombok.Data;

import java.util.List;


@Data
public class Transport {
    private String sequenceNumber;

    private TransportStageType stage;

    private String carrierScac;

    private TransportModeType mode;

    private TransportMeansType means;

    private String meansDescription;

    private String vesselName;

    private String vesselFlagCountry;

    private String serviceName;

    private String code;

    private String conveyanceNumber;

    private List<Location> locations;
}
