package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransactionInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import java.util.List;
import lombok.Data;

@Data
public class TestContract implements Contract {

    private String carrierId;

    private String shipperId;

    private String forwarderId;

    private String bookerId;

    private Party carrier;

    private String inttraReference;

    private BookingState bookingStateValue;

    private String shipmentId;

    private String carrierReferenceNumber;

    private Party booker;

    @Override
    public Party getParty(PartyRole partyRole) {
        return null;
    }

    @Override
    public List<Party> getParties() {
        return null;
    }

    public List<LocationIdentifier> getTransactionLocationIdentifiers() {
        return null;
    }

    @Override
    public List<TransactionParty> getTransactionParties() {
        return null;
    }

    @Override
    public List<Location> getTransactionLocations() {
        return null;
    }
}
