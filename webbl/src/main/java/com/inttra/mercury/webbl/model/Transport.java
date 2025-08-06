package com.inttra.mercury.webbl.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.webbl.model.types.TransportMeansType;
import com.inttra.mercury.webbl.model.types.TransportModeType;
import com.inttra.mercury.webbl.model.types.TransportStageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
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

    private Date sailDate;

    private List<Location> locations;
}
