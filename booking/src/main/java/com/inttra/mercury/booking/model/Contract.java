package com.inttra.mercury.booking.model;

import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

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
    public List<CargoLine> getCargoLines();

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
    
    public Date getMessageDate();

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

    /**
     * returns Business errors in case of validation
     * failures
     */
    List<Error> getErrors();

    /**
     * returns Business errors in case of validation
     * failures
     */
    void setErrors(List<Error> errors);

}
