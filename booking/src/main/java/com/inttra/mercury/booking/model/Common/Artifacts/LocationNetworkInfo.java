package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
@Data
public class LocationNetworkInfo {

    private static final String KEY_STR = "%s_%s";

    private Map<String,Geography> resolvedGeographyList = new HashMap<>();

    private Map<String, Country> resolvedCountryList = new HashMap<>();


    public void addToResolvedGeographyList(String identifierType, String identifierValue,Geography geography){
        String key = String.format(KEY_STR, identifierType,identifierValue);
        resolvedGeographyList.putIfAbsent(key, geography);
    }

    public void addToResolvedCountryList(String identifierType, String identifierValue, Country country) {
        String key = String.format(KEY_STR, identifierType, identifierValue);
        resolvedCountryList.putIfAbsent(key, country);
    }

    private Optional<Country> getResolvedCountry(String identifierType, String identifierValue) {
        String key = String.format(KEY_STR, identifierType, identifierValue);
        return resolvedCountryList.containsKey(key)
            ? Optional.ofNullable(resolvedCountryList.get(key))
            : Optional.empty();
    }

    private Optional<Geography> getResolvedGeography(String identifierType, String identifierValue) {
        String key = String.format(KEY_STR, identifierType, identifierValue);
        return resolvedGeographyList.containsKey(key)
            ? Optional.ofNullable(resolvedGeographyList.get(key))
            : Optional.empty();
    }

    public Optional<Country> getResolvedCountryForLocation(Location location) {
        if (location != null && location.getCountry() != null
            && !Strings.isNullOrEmpty(location.getCountry().getCountryCodeType())
            && !Strings.isNullOrEmpty(location.getCountry().getCountryCodeValue())) {
            return getResolvedCountry(location.getCountry().getCountryCodeType(),
                location.getCountry().getCountryCodeValue());
        }
        return Optional.empty();
    }

    public Optional<Geography> getResolvedGeographyForLocation(Location location) {
        if (location != null && location.getIdentifierType() != null
            && !Strings.isNullOrEmpty(location.getIdentifierValue())) {
            return getResolvedGeography(location.getIdentifierType().toString(),
                location.getIdentifierValue());
        }
        return Optional.empty();
    }
}
