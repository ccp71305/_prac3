package com.inttra.mercury.visibility.common.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class TransportationDate {
    @ApiModelProperty("Transportation date type - EstimatedArrivalDate, ActualArrivalDate, EstimatedDepartureDate, ActualDepartureDate")
    private String transportationDateType;

    @ApiModelProperty("Transportation date time.")
    private Date transportationDateTime;
}
