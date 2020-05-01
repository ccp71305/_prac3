package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;

import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.csbooking.service.mapper.Util.getLegs;

public class LocationMapper {
    List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> buildTransactionHeaderLocations(BookingDetail bookingDetail) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> transactionHeaderLocations = new ArrayList<>();

        for (Location location : bookingDetail.getPayload().getTransactionLocations()) {
            addLocation(transactionHeaderLocations, location);
        }

        List<Leg> legs = getLegs(bookingDetail);
        for (Leg leg : legs) {
            if (leg.getStartLocation() != null)
                addLocation(transactionHeaderLocations, leg.getStartLocation());
            if (leg.getEndLocation() != null)
                addLocation(transactionHeaderLocations, leg.getEndLocation());
        }
        return transactionHeaderLocations;
    }

    private void addLocation(
            List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> transactionHeaderLocations, Location location) {
        if (location.getCity() != null) {
            TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION transactionHeaderLocation = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION();
            transactionHeaderLocation.setLOCATIONNAME(location.getCity());
            transactionHeaderLocations.add(transactionHeaderLocation);
        }
    }
}