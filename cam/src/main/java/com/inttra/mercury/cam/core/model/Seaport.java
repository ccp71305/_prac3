package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.constraints.Min;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Seaport {
    /**
     * Required field of seaport location id
     */
    @Min(1)
    private int locationId;

    /**
     * Corresponding UNLOC code, optional
     */
    private String unlocCode;

    private int countryId;

    private String continent;

    private String locationName;

    private String subdivisionName;

    private String countryName;

    public Seaport(int locationId) {
        this.locationId = locationId;
    }

    public Seaport(@NonNull final Geography geography) {
        updateWith(geography);
    }

    public void updateWith(@NonNull final Geography geography) {
        setLocationId(geography.getLocationId());
        setUnlocCode(geography.getUnLocode());
        setCountryId(geography.getCountryId());
        setCountryName(geography.getCountryName());
        setSubdivisionName(geography.getSubdivisionName());
        setLocationName(geography.getLocationName());
    }
}
