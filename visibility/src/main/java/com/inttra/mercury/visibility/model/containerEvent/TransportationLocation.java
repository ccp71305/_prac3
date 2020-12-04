package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class TransportationLocation extends Location {
    @ApiModelProperty(value = "Type of port.", required = true)
    private LocationType locationType;

    @ApiModelProperty(value = "List of transportation dates associated with this port of call.")
    private Set<TransportationDate> transportationDates;
}
