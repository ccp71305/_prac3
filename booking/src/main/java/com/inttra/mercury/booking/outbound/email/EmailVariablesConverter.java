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
        vars.put("ProcessedTimeInGMT", simpleDateFormat.format(System.currentTimeMillis()));

        vars.put("Contract", contract);

        // Convert enum type is the for object for easy access
        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }
        for (Leg leg : contract.getTransportLegs()) {
            vars.put(leg.getStage().name(), leg);
        }
        for (Location location : contract.getTransactionLocations()) {
            vars.put(location.getLocationType().name(), location);
        }
        for (BRReference reference : contract.getReferences()) {
            vars.put(reference.getReferenceType().name(), reference);
        }

        return vars;
    }

}
