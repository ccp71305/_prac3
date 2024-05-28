package com.inttra.mercury.visibility.common.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.Size;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class Location {
    @ApiModelProperty(value = "Location identifier type", allowableValues = "UNLOC, Alias", required = true)
    private LocationIdentifierType identifierType;

    @ApiModelProperty(value = "Unique identifier for this location", required = true)
    private String identifierValue;

    @Size(max = 256)
    @ApiModelProperty(value = "Name of location")
    private String name;
}
