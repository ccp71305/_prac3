package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

@Singleton
public class EmailVariablesConverter {

    public EmailVariablesConverter() {
    }

    public Map<String, Object> convert(BookingRequestContract contract) {
        Map<String, Object> vars = new HashMap<>();

        // Summary section
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        // TODO: need to confirm with prod which date should use
        vars.put("processedTimeInGMT", simpleDateFormat.format(System.currentTimeMillis()));
        vars.put("contract", contract);
        for (TransactionParty party : contract.getParties()) {
            if (PartyRole.Carrier.name().equals(party.getPartyRole())) {
                vars.put("carrier", party);
            } else if (PartyRole.BookingOffice.name().equals(party.getPartyRole())) {
                vars.put("bookingOffice", party);
            } else if (PartyRole.Booker.name().equals(party.getPartyRole())) {
                vars.put("booker", party);
            }
        }
        for (Leg leg : contract.getTransportLegs()) {
            if (leg.getStage() == TransportStageType.MainCarriage) {
                vars.put("mainCarriageLeg", leg);
            }
        }
        for (Location location : contract.getTransactionLocations()) {
            if (location.getLocationType() == LocationType.PlaceOfReceipt) {
                vars.put("placeOfReceipt", location);
            } else if (location.getLocationType() == LocationType.PlaceOfDelivery) {
                vars.put("placeOfDelivery", location);
            }
        }
        for (BRReference reference : contract.getReferences()) {
            if (reference.getReferenceType() == BRReferenceType.UniqueConsignmentNumber) {
                vars.put("uniqueConsignmentNumber", reference);
            } else if (reference.getReferenceType() == BRReferenceType.CanadianCargoControlNumber) {
                vars.put("canadianCargoControlNumber", reference);
            }
        }

        return vars;
    }

}
