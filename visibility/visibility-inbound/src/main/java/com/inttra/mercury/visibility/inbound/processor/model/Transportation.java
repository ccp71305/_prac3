package com.inttra.mercury.visibility.inbound.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselCoordinates;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Transportation {
    private String transportStage;
    private String voyageNumber;
    private String transportMode;
    private String vesselOperator;
    private Identifier vesselIdentifier;
    private String vesselName;
    private List<Location> transportationLocations;
    private String vesselCountryFlag;
    private VesselCoordinates vesselCoordinates;
}
