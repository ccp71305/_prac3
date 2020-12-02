package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class TransportationDetail {
    private VesselDetail vesselDetails;
    private String voyageNumber;
    List<TransportationLocation> transportationLocations;
}
