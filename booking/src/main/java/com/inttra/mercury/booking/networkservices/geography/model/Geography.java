package com.inttra.mercury.booking.networkservices.geography.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Geography {

    private Integer locationId;

    private String locationName;

    private String subdivisionName;

    private Integer countryId;

    private String countryName;

    private String unLocode;

    private String countryCode;

    private Boolean customLocation;

    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCustomLocation() {
        return customLocation == null ? false : Boolean.valueOf(customLocation);
    }

    public Geography(Integer locationId, String locationName, String subdivisionName, Integer countryId, String countryName, String unLocode, String countryCode) {
        this(locationId, locationName, subdivisionName, countryId, countryName, unLocode, countryCode, false);
    }
}
