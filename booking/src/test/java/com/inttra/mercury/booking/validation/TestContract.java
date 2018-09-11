package com.inttra.mercury.booking.validation;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.Data;

@Data
public class TestContract implements Contract {

	private Date now = new Date(LocalDateTime.now());
	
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
    
    private String payloadID;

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
    public Contact getTransactionContact() {
        return null;
    }

    @Override
    public List<CargoLine> getCargoLines()  {
        return Collections.emptyList();
    }
    
    @Override
    public Date getCreationDate() {
    	return now;
    }
    
    @Override
    public void setCreationDate(Date now) {
    	this.now = now;
    }

    @Override
    public Date getMessageDate() {
    	return now;
    }
    
    @Override
    public void setMessageDate(Date now) {
    	this.now = now;
    }
    
}
