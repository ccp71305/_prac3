package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.e2open.watermill.proto.logistics.Country;
import com.e2open.watermill.proto.logistics.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.watermill.booking.transformer.TransformerHelper;
import com.inttra.mercury.watermill.booking.type.CountryCodeTypeMap;
import com.inttra.mercury.watermill.booking.type.LocationDateTypeMap;
import com.inttra.mercury.watermill.booking.type.TransactionLocationTypeMap;

import java.util.List;

public class BKLocationTransformer {
    public void transform(BookingTransaction.Builder bookingBuilder,
                          List<Location> locations) {
        for (Location location : locations) {
            BookingTransaction.Location.Builder locBuilder = BookingTransaction.Location.newBuilder();
            locBuilder.setLocationType(TransactionLocationTypeMap.resolve(location.getLocationType()));

            com.e2open.watermill.proto.logistics.LocationDetails locDetails = transform(location);
            locBuilder.setLocation(locDetails);

            List<LocationDate> locDates = location.getLocationDates();
            if (locDates != null) {
                for (LocationDate locDate : locDates) {
                    if (locDate != null) {
                        BookingTransaction.Location.LocationDate.Builder locationDateBuilder =
                                BookingTransaction.Location.LocationDate
                                        .newBuilder();
                        if(locDate.getLocalDateTime() != null) {
                            locationDateBuilder.setDateType(LocationDateTypeMap.resolve(locDate.getType()));
                            locationDateBuilder.setDate(TransformerHelper.buildDateTime(locDate.getLocalDateTime()));
                            locBuilder.addLocationDates(locationDateBuilder.build());
                        }
                    }
                }
            }
            bookingBuilder.addTransactionLocations(locBuilder.build());
        }
    }

    public com.e2open.watermill.proto.logistics.LocationDetails transform(Location location) {
        com.e2open.watermill.proto.logistics.LocationDetails.Builder locationDetailsBuilder =
                com.e2open.watermill.proto.logistics.LocationDetails.newBuilder();
        if (location.getIdentifierValue() != null) {
            locationDetailsBuilder.setIdentifierValue(location.getIdentifierValue());
            locationDetailsBuilder.setIdentifierType(LocationIdentifierType.LOCATION_IDENTIFIER_TYPE_UNLOC);
        }
        if (location.getCity() != null) {
            locationDetailsBuilder.setCity(location.getCity());
        }
        if (location.getSubdivision() != null) {
            locationDetailsBuilder.setSubDivision(location.getSubdivision());
        }
        if (location.getCountry() != null) {
            Country.Builder countryBuilder = Country.newBuilder();
            if(location.getCountry().getCountryName() != null) {
                countryBuilder.setCountryName(location.getCountry().getCountryName());
            }
            if(location.getCountry().getCountryCodeValue() != null) {
                countryBuilder.setCodeValue(location.getCountry().getCountryCodeValue());
            }
            if(location.getCountry().getCountryCodeType() != null) {
                countryBuilder.setCodeType(CountryCodeTypeMap.resolve(location.getCountry().getCountryCodeType()));
            }
            Country country = countryBuilder.build();
            locationDetailsBuilder.setCountry(country);
        }
        if (location.getLocationSystemLiteral() != null) {
            locationDetailsBuilder.setLocationSystemLiteral(location.getLocationSystemLiteral());
        }
        return locationDetailsBuilder.build();
    }
}
