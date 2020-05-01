package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;

import java.util.ArrayList;
import java.util.List;

public class LocationMapper {
    List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> buildTransactionHeaderLocations(BookingDetail bookingDetail) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> transactionHeaderLocations = new ArrayList<>();

        for (Location location : bookingDetail.getPayload().getTransactionLocations()) {
            addLocation(transactionHeaderLocations, location);
        }

        List<TransportLeg> transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
        for (TransportLeg transportLeg : transportLegs) {
            if (transportLeg.getStartLocation() != null)
                addLocation(transactionHeaderLocations, transportLeg.getStartLocation());
            if (transportLeg.getEndLocation() != null)
                addLocation(transactionHeaderLocations, transportLeg.getEndLocation());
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