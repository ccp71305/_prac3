package com.inttra.mercury.reportbridge.booking.persistence.model;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZoneOffset;
import java.util.Date;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingLocation {
    private long locationId;
    private long versionId;
    private Date partitionDate;
    private String locationType;
    private String cityName;
    private String unlocCode;
    private String subDivision;
    private String countryName;
    private String countryCode;
    private Date earliestDepartureDate;
    private Date latestDeliveryDate;
    private Date blReleaseDate;
    private Date estimatedArrivalDate;
    private Date estimatedDepartureDate;
    private Date closingDate;


    public BookingLocation(long versionId, Date partitionDate, Location location, LocationAdditionalInfo locationAdditionalInfo) {
        this.versionId = versionId;
        this.partitionDate = partitionDate;
        if (location != null && locationAdditionalInfo != null) {
            Geography geo = locationAdditionalInfo.getGeography();
            if (geo != null) {
                this.locationType = locationAdditionalInfo.getLocationType().name();
                this.cityName = geo.getLocationName();
                this.unlocCode = geo.getUnLocode();
                this.subDivision = geo.getSubdivisionName();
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
