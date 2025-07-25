package com.inttra.mercury.visibility.common.model.containerEvent;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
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
    @Valid
    @ApiModelProperty(value = "Vessel details.")
    private VesselDetail vesselDetails;

    @Size(max = 17)
    @ApiModelProperty(value = "Voyage number for this transportation plan.")
    private String voyageNumber;

    @Valid
    @ApiModelProperty(value = "List of unique ports include with this transportation plan.")
    private List<TransportationLocation> transportationLocations;

    @ApiModelProperty(hidden = true)
    @DynamoDBIgnore
    private boolean transportationDetailsPresent;
}
