package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationReport {

    private LocationIdentifierType identifierType;

    private String identifierValue;

    private String city;

    private String subdivision;

    private String locationResolvedAlias;

    private String locationSystemLiteral;

    private String countryCodeType;

    private String countryCodeValue;

    private String countryName;

    private LocationType locationType;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime earliestDepartureDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime latestDeliveryDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime blReleaseDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime estimatedArrivalDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime amsFilingDueDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime estimatedDepartureDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime closingDate;

    public LocationReport(Location location, LocationAdditionalInfo locationAdditionalInfo) {
        if (location != null) {
            this.locationResolvedAlias = location.getLocationResolvedAlias();
            this.locationSystemLiteral = location.getLocationSystemLiteral();
            this.city = location.getCity();
            this.identifierType = location.getIdentifierType();
            this.identifierValue = location.getIdentifierValue();
            this.subdivision = location.getSubdivision();
            this.countryCodeType = location.getCountry() != null ? location.getCountry().getCountryCodeType().name() : null;
            this.countryCodeValue = location.getCountry() != null ? location.getCountry().getCountryCodeValue() : null;
            this.countryName = location.getCountry() != null ? location.getCountry().getCountryName() : null;
            this.locationType = location.getLocationType();
        }

        if (locationAdditionalInfo != null) {
            Geography geo = locationAdditionalInfo.getGeography();
            if (geo != null) {
                this.city = geo.getLocationName();
                this.identifierType = LocationIdentifierType.UNLOC;
                this.identifierValue = geo.getUnLocode();
                this.subdivision = geo.getSubdivisionName();
                this.countryName = geo.getCountryName();
            }
            Country country = locationAdditionalInfo.getCountry();
            if (country != null) {
                this.countryName = country.getStandardName();
                country.getIdentifiers().stream().filter(x -> x.getType() == CountryIdentifierType.ISOAlpha2).findFirst().map(x -> {
                    this.countryCodeValue = x.getValue();
                    this.countryCodeType = String.valueOf(x.getType());
                    return true;
                });
            }
        }
    }

}
