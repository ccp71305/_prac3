package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.apache.http.MethodNotSupportedException;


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
    public List<TransactionReference> calcTransactionReferences();

    @JsonIgnore
    public List<TransportLeg> calcTrasnportLegs();

    @JsonIgnore
    public List<CargoLine> getCargoLines();

    @JsonIgnore
    List<Equipment> getEquipments() throws MethodNotSupportedException;
}
