package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;

import java.util.Collections;
import java.util.List;

public interface Contract {

	@JsonIgnore
    public String getCarrierId();

	@JsonIgnore
    public String getShipperId();

	@JsonIgnore
    public String getForwarderId();

	@JsonIgnore
    public String getBookerId();

	@JsonIgnore
    public Party getCarrier();

	@JsonIgnore
    public String getInttraReference();

	@JsonIgnore
    public void setInttraReference(String inttraReference);
	
	@JsonIgnore
    public BookingState getBookingStateValue();

	@JsonIgnore
    public String getCarrierReferenceNumber();

	@JsonIgnore
    public String getShipmentId();

	@JsonIgnore
    public Party getBooker();

    @JsonIgnore
    public Party getParty(PartyRole partyRole);

    @JsonIgnore
    public List<? extends Party> getParties();
    
	@JsonIgnore
    public List<TransactionParty> getTransactionParties();

    @JsonIgnore
    public List<Location> getTransactionLocations();
    
    @JsonIgnore
    public Contact getTransactionContact();
    
    
    /**
     * If this message expresses transaction references, return them. Otherwise
     * return an empty list.
     */
    public default List<TransactionReference> calcTransactionReferences() {
    	return Collections.emptyList();
    }

    /**
     * If this message expresses a transport plan, return it. Otherwise
     * return an empty list.
     */
    public default List<TransportLeg> calcTrasnportLegs() {
    	return Collections.emptyList();
    }

    @JsonIgnore
    public default List<PackageDetails> calcPackageDetails() {
        return Collections.emptyList();
    }

    /**
     * If this message expresses any Equipment, return it. Otherwise
     * return an empty list.
     */
    public default List<Equipment> calcEquipment() {
    	return Collections.emptyList();
    }
    
    /**
     * If this message expresses a SI (documentation) due date, return it.
     * Otherwise return null.
     */
    public default Date calcSiDueDate() {
    	return null;
    }
    
    /**
     * If this message expresses a VGM due date, return it.
     * Otherwise return null.
     */
    public default Date calcVgmDueDate() {
    	return null;
    }
    
    public Date getCreationDate();
    
    public void setCreationDate(Date creationDate);
    
    public Date getMessageDate();
    
    public void setMessageDate(Date messageDate);
    
    public String getPayloadID();
    
    public void setPayloadID(String payloadId);
    
    public String getGlobalId();
    
    public void setGlobalId(String globalId);

    @JsonIgnore
    public default boolean isSplit() {
    	return false;
    }
    
    /**
     * If this message expresses a carrier source booking number, return it.
     * Otherwise return null.
     */
    public default String calcCarrierSourceBookingNumber() {
    	return null;
    }
}
