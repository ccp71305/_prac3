package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;

import com.inttra.mercury.booking.validation.ValidationContext;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@EqualsAndHashCode
@DynamoDBDocument
@JsonPropertyOrder({
    "locationType",
    "locationDate" ,
    "identifierType",
    "identifierValue",
    "city",
    "subdivision",
    "country",
    "locationSystemLiteral" })
public class Location {
	
	public static final String ERROR_200033 = "200033";
	
	public static final String ERROR_200036 = "200036";

    private LocationType locationType;

    private LocationDate locationDate;

    private LocationIdentifierType identifierType;

    @Size(min = 1)
    private String identifierValue;

    @Size(min = 1, max = 256, message = ERROR_200033)
    private String city;

    @Size(min = 1, max = 70, message = ERROR_200036)
    private String subdivision;

    @Valid
    private Country country;

    private String locationSystemLiteral;

    private String locationResolvedAlias;

    public long getLocationTypeCount(List<Location> locationList, LocationType locationType) {
        return locationList.stream().filter(p -> locationType.equals(p.getLocationType())).count();
    }

    public List<Location> getSpecificLocationType(List<Location> locationList, LocationType locationType) {
        return locationList.stream()
                .filter(p -> locationType.equals(p.getLocationType()))
                .collect(Collectors.toList());
    }

    public List<LocationAdditionalInfo> getSpecificLocationInfoList(ValidationContext context, LocationType locationType) {
        return context.getTransactionLocationAddInfoList()
                .stream()
                .filter(locationAdditionalInfo -> locationAdditionalInfo != null
                        && locationAdditionalInfo.getLocationType() != null
                        && locationAdditionalInfo.getGeography() != null)
                .filter(locationAdditionalInfo -> (locationAdditionalInfo.getLocationType() == locationType))
                .filter(locationAdditionalInfo -> (locationAdditionalInfo.getGeography().getLocationId() != null))
                .collect(Collectors.toList());
    }

    public boolean isResolvedCountry(Location location, ValidationContext context) {
        return ((Optional.of(location)
                .map(Location::getCountry)
                .filter(
                        country ->
                                CountryCodeType.ISO.toString().equalsIgnoreCase(country.getCountryCodeType()))
                .filter(country -> !Strings.isNullOrEmpty(country.getCountryCodeValue()))
                .isPresent())
                && (context
                .getTransactionLocationAddInfoList()
                .stream()
                .filter(
                        locationAdditionalInfo1 ->
                                locationAdditionalInfo1
                                        .getIdentifierValue()
                                        .equalsIgnoreCase(location.getIdentifierValue())
                                        && !locationAdditionalInfo1.isResolvedCountry())
                .findFirst()
                .isPresent()));
    }
}
