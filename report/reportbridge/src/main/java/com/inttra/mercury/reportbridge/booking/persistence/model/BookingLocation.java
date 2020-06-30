package com.inttra.mercury.reportbridge.booking.persistence.model;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import lombok.Data;

import java.time.ZoneOffset;
import java.util.Date;
import java.util.Objects;

@Data
public class BookingLocation {
    private long locationId;
    private long versionId;
    private String locationType;
    private String cityName;
    private String stateName;
    private String countryName;
    private String unlocCode;
    private String countryCode;
    private Date earliestDepartureDate;
    private Date latestDeliveryDate;
    private Date blReleaseDate;
    private Date estimatedArrivalDate;
    private Date estimatedDepartureDate;
    private Date closingDate;


    public BookingLocation(long versionId, Location location, LocationAdditionalInfo locationAdditionalInfo) {
        Geography geo = locationAdditionalInfo.getGeography();
        if (geo != null) {
            this.locationType = locationAdditionalInfo.getLocationType().name();
            this.cityName = geo.getLocationName();
            this.unlocCode = geo.getUnLocode();
            this.stateName = geo.getSubdivisionName();
            this.countryName = geo.getCountryName();
        }
        Country country = locationAdditionalInfo.getCountry();
        if (country != null) {
            this.countryName = country.getStandardName();
            this.countryCode =  country.getIdentifiers().stream()
                    .filter(identifier -> CountryIdentifierType.ISOAlpha2.equals(identifier.getType()))
                    .filter(Objects::nonNull)
                    .map(CountryIdentifier::getValue)
                    .filter(Objects::nonNull)
                    .findFirst().orElse(null);
        }

        this.earliestDepartureDate = getNamedLocationDate(location, LocationDateType.EarliestDepartureDate);
        this.latestDeliveryDate = getNamedLocationDate(location, LocationDateType.LatestDeliveryDate);
        this.blReleaseDate = getNamedLocationDate(location, LocationDateType.BLReleaseDate);
        this.estimatedArrivalDate = getNamedLocationDate(location, LocationDateType.EstimatedArrivalDate);
        this.estimatedDepartureDate = getNamedLocationDate(location, LocationDateType.EstimatedDepartureDate);
    }

    private Date getNamedLocationDate(Location location, LocationDateType locationDateType) {
        if (location != null && location.getLocationDates() != null) {
            return location.getLocationDates().stream()
                    .filter(Objects::nonNull)
                    .filter(locationDate -> locationDateType.equals(locationDate.getType()))
                    .filter(Objects::nonNull)
                    .map(locationDate -> locationDate.getLocalDateTime())
                    .filter(Objects::nonNull)
                    .map(localDatetime -> Date.from(localDatetime.toInstant(ZoneOffset.UTC)))
                    .findFirst().orElse(null);
        }

        return null;
    }

    public boolean isValid() {
        return !Strings.isNullOrEmpty(locationType) && !Strings.isNullOrEmpty(unlocCode);
    }
}
