package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.atlantida.network.geography.Geography;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@ApiModel(value = "Location")
public class CanonicalLocation {
    @ApiModelProperty(value = "Inttra-specific location identifier")
    private int locationId;

    @ApiModelProperty(value = "UN Location code", example = "USNYC")
    private String unloCode;

    @ApiModelProperty(value = "Inttra-specific country identifier")
    private int countryId;

    @ApiModelProperty(value = "City/Location name", example = "New York")
    private String locationName;

    @ApiModelProperty(value = "State/Subdivision name", example = "New York")
    private String subdivisionName;

    @ApiModelProperty(example = "UNITED STATES")
    private String countryName;

    @ApiModelProperty(value = "ISO Alpha 2 country code", example = "US")
    private String countryCode;

    public static CanonicalLocation fromGeography(Geography geography) {
        return CanonicalLocation.builder()
                .locationId(geography.getLocationId())
                .unloCode(geography.getUnLocode())
                .countryId(geography.getCountryId())
                .locationName(geography.getLocationName())
                .subdivisionName(geography.getSubdivisionName())
                .countryName(geography.getCountryName())
                .countryCode(geography.getCountryCode())
                .build();
    }
}
