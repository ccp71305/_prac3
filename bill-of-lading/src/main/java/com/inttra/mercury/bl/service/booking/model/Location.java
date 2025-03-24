package com.inttra.mercury.bl.service.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
    private String locationType;

    private String city;

    private String identifierType;

    private String identifierValue;

    private String subdivision;

    private Country country;

    @JsonIgnore
    public com.inttra.mercury.bl.model.Location getBLLocation() {
        return com.inttra.mercury.bl.model.Location.builder()
                .city(city)
                .identifierType(identifierType)
                .identifierValue(identifierValue)
                .subdivision(subdivision)
                .countryName(country != null ? country.getCountryName() : null)
                .countryCodeValue(country != null ? country.getCountryCodeValue() : null)
                .countryCodeType(country != null ? country.getCountryCodeType() : null)
                .build();
    }
}
