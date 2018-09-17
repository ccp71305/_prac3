package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class CanonicalLocation {
    private int locationId;

    private String unloCode;

    private int countryId;

    private String locationName;

    private String subdivisionName;

    private String countryName;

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
