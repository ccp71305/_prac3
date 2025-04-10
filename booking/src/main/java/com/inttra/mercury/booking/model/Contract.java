package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOffer;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import java.util.Collections;
import java.util.List;

public interface Contract {

	@JsonIgnore
    String getCarrierId();

	@JsonIgnore
    String getShipperId();

	@JsonIgnore
    String getForwarderId();

	@JsonIgnore
    String getBookerId();

	@JsonIgnore
    Party getCarrier();

	@JsonIgnore
    String getInttraReference();

	@JsonIgnore
    void setInttraReference(String inttraReference);
	
	@JsonIgnore
    BookingState getBookingStateValue();

	@JsonIgnore
    String getCarrierReferenceNumber();

	@JsonIgnore
    String getShipmentId();

	@JsonIgnore
    Party getBooker();

    @JsonIgnore
    Party getParty(PartyRole partyRole);

    @JsonIgnore
    List<? extends Party> getParties();
    
	@JsonIgnore
    List<TransactionParty> getTransactionParties();

    @JsonIgnore
    List<Location> getTransactionLocations();
    
    @JsonIgnore
    Contact getTransactionContact();

    /**
     * If this message expresses transaction references, return them. Otherwise
     * return an empty list.
     */
    default List<TransactionReference> calcTransactionReferences() {
    	return Collections.emptyList();
    }

    /**
     * If this message expresses a transport plan, return it. Otherwise
     * return an empty list.
     */
    default List<TransportLeg> calcTrasnportLegs() {
    	return Collections.emptyList();
    }

    @JsonIgnore
    default List<PackageDetails> calcPackageDetails() {
        return Collections.emptyList();
    }

    /**
     * If this message expresses any Equipment, return it. Otherwise
     * return an empty list.
     */
    default List<Equipment> calcEquipment() {
    	return Collections.emptyList();
    }
    
    /**
     * If this message expresses a SI (documentation) due date, return it.
     * Otherwise return null.
     */
    default Date calcSiDueDate() {
    	return null;
    }
    
    /**
     * If this message expresses a VGM due date, return it.
     * Otherwise return null.
     */
    default Date calcVgmDueDate() {
    	return null;
    }
    
    Date getCreationDate();
    
    void setCreationDate(Date creationDate);
    
    Date getMessageDate();
    
    void setMessageDate(Date messageDate);
    
    String getPayloadID();
    
    void setPayloadID(String payloadId);
    
    String getGlobalId();
    
    void setGlobalId(String globalId);

    List<String> getGeneralComments();

    void setGeneralComments(List<String> generalComments);

    @JsonIgnore
    default boolean isSplit() {
    	return false;
    }
    
    /**
     * If this message expresses a carrier source booking number, return it.
     * Otherwise return null.
     */
    default String calcCarrierSourceBookingNumber() {
    	return null;
    }
    
    Channel getChannel();
    
    void setChannel(Channel channel);

    @JsonIgnore
    default String getSpotRateId() { return null; }

    @JsonIgnore
    default List<ValueAddedServiceOffer> getValueAddedServiceOffers(){ return null; }

    default void setValueAddedServiceOffers(List<ValueAddedServiceOffer> valueAddedServiceOffers) {}

    default void setPackageDetails(List<PackageDetails> packageDetails) {}

    @JsonIgnore
    default boolean isViaExternalLink() {return false;}

    @JsonIgnore
    default boolean isReinstated() {return false;}

    default void setReinstated(boolean reinstated) {}

    @JsonIgnore
    default boolean isCargoRoRoIndicator() {return false;}

    default void setCargoRoRoIndicator(boolean roRoIndicator) {}

    @JsonIgnore
    default boolean isCargoBreakBulkIndicator() {return false;}

    default void setCargoBreakBulkIndicator(boolean roRoIndicator) {}
    
    
}
