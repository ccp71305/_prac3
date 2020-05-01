package com.inttra.mercury.csbooking.service.mapper;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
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
            List<Leg> legs = getLegs(bookingDetail);
            return legs.stream()
                    .findFirst()
                    .map(Leg::getStartLocation)
                    .map(x -> {
                        if (LocationIdentifierType.UNLOC == x.getIdentifierType()) {
                            return x.getIdentifierValue().substring(0, 2);
                        } else {
                            return x.getCountry() != null ? x.getCountry().getCountryCodeValue() : null;
                        }
                    });
        }
        throw new RequiredFieldException("CountryOfExport not found");
    }

    static String getCountryOfImport(BookingDetail bookingDetail) {
        if (isCustomerActiveStates(bookingDetail)) {
            return getLocationCountryCode(bookingDetail, LocationType.PlaceOfDelivery)
                    .orElseThrow(() -> new RequiredFieldException("CountryOfImport is not found!"));
        } else if (isCarrierActiveStates(bookingDetail)) {
            List<Leg> legs = getLegs(bookingDetail);
            Location endLocation = legs.get(legs.size() - 1).getEndLocation();
            if (endLocation != null && endLocation.getCountry() != null
                    && endLocation.getCountry().getCountryCodeValue() != null)
                return endLocation.getCountry().getCountryCodeValue();
            if (endLocation != null) {
                if (LocationIdentifierType.UNLOC == endLocation.getIdentifierType())
                    return endLocation.getIdentifierValue();
                else if (endLocation.getCountry() != null) {
                    return endLocation.getCountry().getCountryCodeValue();
                }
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

    static List<Leg> getLegs(BookingDetail bookingDetail) {
        if (isCustomerActiveStates(bookingDetail)) {
            return ((BookingRequestContract) bookingDetail.getPayload()).getTransportLegs();
        } else if (isCarrierActiveStates(bookingDetail)) {
            return ((ConfirmPendingMessage) bookingDetail.getPayload()).getTransportLegs();
        }
        throw new RuntimeException("Transport Legs not found");
    }
}