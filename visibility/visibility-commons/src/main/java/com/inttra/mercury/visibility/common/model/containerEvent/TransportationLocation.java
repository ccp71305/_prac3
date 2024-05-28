package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.Size;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "TransportLocation")
/*
 * Swagger documentation has a conflict with other Transportation... class names
 * To be consistent, renaming this Object name from TransportationLocation to TransportLocation
 */
public class TransportationLocation extends Location {
    @ApiModelProperty(value = "Type of port.", required = true)
    private LocationType locationType;

    @Size(max = 2)
    @ApiModelProperty(value = "List of transportation dates associated with this port of call.")
    private Set<TransportationDate> transportationDates;

    @ApiModelProperty(value = "True - Do not send in outbound. False - Send in outbound", hidden = true)
    private boolean ignoreForOutbound;

    @ApiModelProperty(value = "Unique identifier for this location", hidden = true)
    @JsonIgnore
    public String getId() {
        return ((locationType != null) ? locationType.name() : "null") + " : " +
                ((this.getIdentifierType() != null) ? this.getIdentifierType().name() : "null") + " : " +
                this.getIdentifierValue();
    }
}
