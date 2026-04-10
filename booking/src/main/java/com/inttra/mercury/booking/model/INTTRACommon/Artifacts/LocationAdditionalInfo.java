package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationAdditionalInfo {
    private LocationType locationType;
    private Geography geography;
    private Country country;
    private String identifierValue;
    private String countryIdentifierValue;
    private LocationIdentifierType locationIdentifierType;

    public LocationAdditionalInfo(LocationType locationType, Geography geography, Country country, String identifierValue, String countryIdentifierValue) {
        this.locationType = locationType;
        this.geography = geography;
        this.country = country;
        this.identifierValue = identifierValue;
        this.countryIdentifierValue = countryIdentifierValue;
        this.locationIdentifierType = null;
    }


    public boolean isResolved(){
        if(this.getLocationType() != null
                && this.geography != null
                && this.geography.getLocationId() != null) {
            return true;
        }
        else{
            return false;
        }
    }
    

    public boolean isResolvedCountry(){
        if(this.country != null
                && this.country.getId() != null) {
            return true;
        }
        else{
            return false;
        }
    }


    public Optional<String> getCountryISO2Code() {
        if(this.country != null
                && this.country.getIdentifiers() != null) {
            return country.getIdentifiers()
                    .stream()
                    .filter(ci -> ci.getType().equals(CountryIdentifierType.ISOAlpha2))
                    .map(CountryIdentifier::getValue)
                    .findFirst();
        } else {
            return Optional.empty();
        }
    }

}