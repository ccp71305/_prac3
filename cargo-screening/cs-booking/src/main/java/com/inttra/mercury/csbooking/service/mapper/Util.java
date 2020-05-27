package com.inttra.mercury.csbooking.service.mapper;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.csbooking.service.RequiredFieldException;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

class Util {

    public static boolean isCustomerActiveStates(BookingDetail bookingDetail) {
        return bookingDetail.getState() == BookingState.REQUEST |
                bookingDetail.getState() == BookingState.AMEND;
    }

    public static boolean isCarrierActiveStates(BookingDetail bookingDetail) {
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
                    .map(Util::getCountryCode)
                    .filter(Objects::nonNull);
        }
        throw new RequiredFieldException("CountryOfExport not found");
    }

    private static String getCountryCode(Location location) {
        if (location == null) {
            return null;
        } else if (LocationIdentifierType.UNLOC == location.getIdentifierType()) {
            return location.getIdentifierValue().substring(0, 2);
        } else {
            return location.getCountry() != null ? location.getCountry().getCountryCodeValue() : null;
        }
    }

    static Optional<String> getCountryOfImport(BookingDetail bookingDetail) {
        if (isCustomerActiveStates(bookingDetail)) {
            return getLocationCountryCode(bookingDetail, LocationType.PlaceOfDelivery);
        } else if (isCarrierActiveStates(bookingDetail)) {
            List<TransportLeg> transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
            if (transportLegs != null && transportLegs.size() > 0) {
                Location endLocation = transportLegs.get(transportLegs.size() - 1).getEndLocation();
                return Optional.ofNullable(getCountryCode(endLocation));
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
                .map(Util::getCountryCode)
                .filter(Objects::nonNull)
                .findFirst();
    }

    public static XMLGregorianCalendar convertToXMLGregorianCalendar(LocalDateTime localDateTime)
            throws DatatypeConfigurationException {
        String iso = localDateTime.toString();
        if (localDateTime.getSecond() == 0 && localDateTime.getNano() == 0) {
            iso += ":00";
        }
        return DatatypeFactory.newInstance().newXMLGregorianCalendar(iso);
    }
}