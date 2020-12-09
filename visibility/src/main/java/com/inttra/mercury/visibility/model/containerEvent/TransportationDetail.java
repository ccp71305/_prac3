package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "TransportDetail")
/*
 * Swagger documentation has a conflict with existing TransportationDetail
 * Need to rename Object name is swagger only.
 */
public class TransportationDetail {
    @ApiModelProperty(value = "Vessel details.")
    private VesselDetail vesselDetails;

    @ApiModelProperty(value = "Voyage number for this transportation plan.")
    private String voyageNumber;

    @ApiModelProperty(value = "List of unique ports include with this transportation plan.")
    List<TransportationLocation> transportationLocations;
}
