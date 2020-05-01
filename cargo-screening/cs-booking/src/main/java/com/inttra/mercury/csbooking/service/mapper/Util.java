package com.inttra.mercury.csbooking.service.mapper;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.csbooking.service.RequiredFieldException;

import java.util.List;
import java.util.Optional;

class Util {
    private static boolean isCustomerActiveStates(BookingDetail bookingDetail) {
        return bookingDetail.getState() == BookingState.REQUEST |
                bookingDetail.getState() == BookingState.AMEND;
    }

    private static boolean isCarrierActiveStates(BookingDetail bookingDetail) {
        return bookingDetail.getState() == BookingState.CONFIRM |
                bookingDetail.getState() == BookingState.PENDING;
    }

    static Optional<String> getCountryOfExport(BookingDetail bookingDetail) {
        if (isCustomerActiveStates(bookingDetail)) {
            return getLocationCountryCode(bookingDetail, LocationType.PlaceOfReceipt);
        } else if (isCarrierActiveStates(bookingDetail)) {
            List<TransportLeg> transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
            return transportLegs.stream()
                    .findFirst()
                    .map(TransportLeg::getStartLocation)
                    .map(Util::getCountryCode);
        }
        throw new RequiredFieldException("CountryOfExport not found");
    }

    private static String getCountryCode(Location location) {
        if (LocationIdentifierType.UNLOC == location.getIdentifierType()) {
            return location.getIdentifierValue().substring(0, 2);
        } else {
            return location.getCountry() != null ? location.getCountry().getCountryCodeValue() : null;
        }
    }

    static String getCountryOfImport(BookingDetail bookingDetail) {
        if (isCustomerActiveStates(bookingDetail)) {
            return getLocationCountryCode(bookingDetail, LocationType.PlaceOfDelivery)
                    .orElseThrow(() -> new RequiredFieldException("CountryOfImport is not found!"));
        } else if (isCarrierActiveStates(bookingDetail)) {
            List<TransportLeg> transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
            if (transportLegs != null && transportLegs.size() > 0) {
                Location endLocation = transportLegs.get(transportLegs.size() - 1).getEndLocation();
                if (endLocation != null && endLocation.getCountry() != null)
                    return getCountryCode(endLocation);
            }
        }
        throw new RequiredFieldException("CountryOfImport not found");
    }

    static String getCountryOfOrigin(BookingDetail bookingDetail) {
        return getCountryOfExport(bookingDetail).orElse(null);
    }

    private static Optional<String> getLocationCountryCode(BookingDetail bookingDetail, LocationType locationType) {
        return bookingDetail.getPayload().getTransactionLocations()
                .stream()
                .filter(location -> locationType == location.getLocationType())
                .map(location -> location.getCountry().getCountryCodeValue())
                .findFirst();
    }
}