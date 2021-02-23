package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.Set;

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
    @Valid
    @ApiModelProperty(value = "Vessel details.")
    private VesselDetail vesselDetails;

    @Size(max = 17)
    @ApiModelProperty(value = "Voyage number for this transportation plan.")
    private String voyageNumber;

    @Valid
    @Size(max = 4)
    @ApiModelProperty(value = "List of unique ports include with this transportation plan.")
    Set<TransportationLocation> transportationLocations;
}
