package com.inttra.mercury.visibility.common.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class TransportationDetail {

    @ApiModelProperty("key locations on the transportation plan - PlaceOfDelivery, PlaceOfReceipt, PortOfLoad, PortOfDischarge, TransshipmentLocation.")
    private String transportationLocationType;

    @ApiModelProperty("UN Location code")
    private String transportationLocationCode;

    @ApiModelProperty("Transportation plan dates - EstimatedArrivalDate, ActualArrivalDate, EstimatedDeparturelDate, ActualDepartureDates")
    private List<TransportationDate> transportationDates;
}
