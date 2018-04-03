package com.inttra.mercury.booking.validation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import lombok.Data;

import java.util.Collections;
import java.util.List;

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
    	return Collections.emptyList();
    }

    @Override
    public List<TransactionParty> getTransactionParties() {
    	return Collections.emptyList();
    }

    @Override
    public List<Location> getTransactionLocations() {
    	return Collections.emptyList();
    }
    
    @Override
    public List<TransactionReference> calcTransactionReferences() {
    	return Collections.emptyList();
    }
    
    @Override
    public List<TransportLeg> calcTrasnportLegs() {
        return Collections.emptyList();
    }

    @Override
    public List<CargoLine> getCargoLines()  {
        return Collections.emptyList();
    }

    @Override
    public List<Equipment> getEquipments()  {
        return Collections.emptyList();
    }
}
