package com.inttra.mercury.booking.inbound.confirmation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCEquipment;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCLeg;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCSplitReason;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class ConfirmPendingMessage implements Contract {

    @DynamoDBTypeConvertedEnum
    @JsonProperty
    @Valid
    private BookingConfirmationStateType bookingState;

    @JsonProperty
    private String senderID;

    @JsonProperty
    private String payloadID;

    @JsonProperty
    @Valid
    private Date messageDate;

    @JsonProperty
    @Valid
    private Date creationDate;

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    @Valid
    private BookingResponseType bookingResponseType;

    @JsonProperty
    private String carrierReferenceNumber;

    @JsonProperty
    private String shipmentId;

    @JsonProperty
    @Valid
    private Date siDueDate;

    @Valid
    @JsonProperty
    private Contact transactionContact;

    @JsonProperty
    private Boolean cargoHazardousIndicator;

    @JsonProperty
    private Boolean cargoControlledEnvironmentIndicator;

    @JsonProperty
    private Boolean cargoEnvironmentalPollutantIndicator;

    @JsonProperty
    private Boolean cargoOutofGaugeIndicator;

    @JsonProperty
    @Valid
    private MoveType moveType;

    @JsonProperty
    private Boolean splitIndicator;

    @JsonProperty
    @Valid
    private BCSplitReason splitReason;

    @JsonProperty
    private String splitSpecifics;

    @JsonProperty
    private String splitDescription;

    @JsonProperty
    private String splitParentInttraReference;

    @JsonProperty
    @Valid
    private BCPendingReasonType pendingReason;

    @JsonProperty
    private String pendingDescription;

    @Valid
    @JsonProperty
    private ManifestFiler complianceDetails;

    @JsonProperty
    @Valid
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<String> carrierCommoditySummary = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<String> carrierHazardousSummary = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<String> vesselRateOfExchange = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<String> carrierTermsAndConditions = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<String> carrierReasonForChange = new ArrayList<String>();

    @Valid
    @JsonProperty
    private List<Location> transactionLocations =
        new ArrayList<Location>();

    @Valid
    @JsonProperty
    private List<BCCharge> acknowledgedCharges = new ArrayList<BCCharge>();

    @Valid
    @JsonProperty
    private List<BCReference> references = new ArrayList<BCReference>();

    @Valid
    @JsonProperty
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();

    @Valid
    @JsonProperty
    private List<BCLeg> transportLegs = new ArrayList<BCLeg>();

    @Valid
    @JsonProperty
    private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

    @Valid
    @JsonProperty
    private List<BCEquipment> equipments = new ArrayList<BCEquipment>();

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<TransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.parties.stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getPartyID(PartyRole pr) {
        return getSinglePartyOfType(pr).map(x -> x.getPartyINTTRACompanyId()).orElse(null);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getCarrierId() {
        return getPartyID(PartyRole.Carrier);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getShipperId() {
        return getPartyID(PartyRole.Shipper);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getForwarderId() {
        return getPartyID(PartyRole.Forwarder);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getBookerId() {
        return getPartyID(PartyRole.Booker);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getCarrier() {
        Optional<TransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }


    @DynamoDBIgnore
    @JsonIgnore
    public Party getBooker() {
        Optional<TransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public BookingState getBookingStateValue() {
    	if (bookingState != null) {
    		return bookingState.getValue();
    	}
    	else {
    		return null;
    	}
    }

    private void addEquipment(BCEquipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<BCEquipment>();
        }
        this.equipments.add(equipment);
    }

    public void addCargoLine(CargoLine cargoLine) {
        if (this.cargoLines == null) {
            this.cargoLines = new ArrayList<CargoLine>();
        }
        this.cargoLines.add(cargoLine);
    }

    public void addTransportLeg(BCLeg leg) {
        if (this.transportLegs == null) {
            this.transportLegs = new ArrayList<BCLeg>();
        }
        this.transportLegs.add(leg);
    }

    public void addTransactionParties(TransactionParty party) {
        if (this.parties == null) {
            this.parties = new ArrayList<TransactionParty>();
        }
        this.parties.add(party);
    }

    public void addReference(BCReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<BCReference>();
        }
        this.references.add(reference);
    }

    public void addCharge(BCCharge bcCharge) {
        if (this.acknowledgedCharges == null) {
            this.acknowledgedCharges = new ArrayList<BCCharge>();
        }
        this.acknowledgedCharges.add(bcCharge);
    }

    public void addTransactionLocation(Location transactionLocation) {
        if (this.transactionLocations == null) {
            this.transactionLocations = new ArrayList<Location>();
        }
        this.transactionLocations.add(transactionLocation);
    }

    public void addGeneralComment(String comment) {
        if (this.generalComments == null) {
            this.generalComments = new ArrayList<String>();
        }
        this.generalComments.add(comment);
    }

    @JsonIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties.stream().map(party -> getTransactionParty(party)).collect(Collectors.toList());
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getParty(PartyRole partyRole) {
        Optional<TransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @JsonIgnore
    private TransactionParty getTransactionParty(TransactionParty requestParty){
        TransactionParty resultParty = new TransactionParty(
            requestParty.getPartyRole().toString(),
            requestParty.getPartyINTTRACompanyId(),
            requestParty.getPartyAlias(),
            requestParty.getPartyName(),
            requestParty.getDunsNumber(),
            requestParty.getPassThroughCode(),
            requestParty.getAddress(),
            requestParty.getContacts(),
            null,
            null
        );

        return resultParty;
    }
    
    @Override
    public List<TransactionReference> calcTransactionReferences() {
    	return Optional.ofNullable(references)
    			.orElse(Collections.emptyList())
    			.stream()
    			.collect(Collectors.toList());
    }
    
    @Override
    public List<TransportLeg> calcTrasnportLegs() {
    	return Optional.ofNullable(transportLegs)
    	.orElse(Collections.emptyList())
    	.stream()
    	.collect(Collectors.toList());
    }
    
}
