package com.inttra.mercury.visibility.common.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeographyWithoutSubdivision implements Comparable<GeographyWithoutSubdivision> {

    public GeographyWithoutSubdivision(Geography geography) {
        this.locationId = geography.getLocationId();
        this.locationName = geography.getLocationName();
        this.countryName = geography.getCountryName();
        this.unLocode = geography.getUnLocode();
        this.countryCode = geography.getCountryCode();
    }
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Integer locationId;
    private String locationName;
    private String countryName;
    private String unLocode;
    private String countryCode;
    @Override
    public int compareTo(GeographyWithoutSubdivision other) {
        return Comparator.nullsFirst(String::compareTo).compare(locationName, locationName);
    }
}
