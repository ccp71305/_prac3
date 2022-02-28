package com.inttra.mercury.visibility.common.model.versions.v1.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.Set;

/*
 * Swagger documentation has a conflict with existing TransportationDetail
 * Need to rename Object name is swagger only.
 */
@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "TransportDetail_v1")
public class TransportationDetail_v1 {
    @Valid
    @ApiModelProperty(value = "Vessel details.")
    private VesselDetail_v1 vesselDetails;

    @Size(max = 17)
    @ApiModelProperty(value = "Voyage number for this transportation plan.")
    private String voyageNumber;

    @Valid
    @ApiModelProperty(value = "List of unique ports include with this transportation plan.")
    Set<TransportationLocation> transportationLocations;
}
