package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PartyIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCEquipment;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCLeg;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCTransactionLocation;
import com.inttra.mercury.booking.model.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.model.confirmation.types.BCSplitReason;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.util.stream.Collectors;
import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class BookingConfirmContract implements Contract {

    @DynamoDBTypeConvertedEnum
    @JsonProperty
    @Valid
    private BookingConfirmationStateType bookingState;

    @JsonProperty
    @Valid
    private String senderID;

    @JsonProperty
    @Valid
    private String payloadID;

    @JsonProperty
    @Valid
    private Date messageDate;

    @JsonProperty
    @Valid
    private Date creationDate;

    @Valid
    @JsonProperty
    private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

    @JsonProperty
    @Valid
    private String inttraReference;

    @JsonProperty
    @Valid
    private String currentVersionIdentifier;

    @JsonProperty
    @Valid
    private long transactionSequence;

    @JsonProperty
    @Valid
    private BookingResponseType bookingResponseType;

    //@JsonProperty
    //private String bookingId;

    @JsonProperty
    @Valid
    private String carrierReferenceNumber;

    @JsonProperty
    @Valid
    private String shipmentId;

    @JsonProperty
    @Valid
    private Date siDueDate;

    @Valid
    @JsonProperty
    private Contact transactionContact;

    @JsonProperty
    @Valid
    private Boolean cargoHazardousIndicator;

    @JsonProperty
    @Valid
    private Boolean cargoControlledEnvironmentIndicator;

    @JsonProperty
    @Valid
    private Boolean cargoEnvironmentalPollutantIndicator;

    @JsonProperty
    @Valid
    private Boolean cargoOutofGaugeIndicator;

    @JsonProperty
    @Valid
    private MoveType moveType;

    @JsonProperty
    @Valid
    private Boolean splitIndicator;

    @JsonProperty
    @Valid
    private BCSplitReason splitReason;

    @JsonProperty
    @Valid
    private String splitSpecifics;

    @JsonProperty
    @Valid
    private String splitDescription;

    @JsonProperty
    @Valid
    private String splitParentInttraReference;

    @JsonProperty
    @Valid
    private BCPendingReasonType pendingReason;

    @JsonProperty
    @Valid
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
    private List<BCTransactionLocation> transactionLocations =
        new ArrayList<BCTransactionLocation>();

    @Valid
    @JsonProperty
    private List<BCCharge> acknowledgedCharges = new ArrayList<BCCharge>();

    @Valid
    @JsonProperty
    private List<BCReference> references = new ArrayList<BCReference>();

    @Valid
    @JsonProperty
    private List<BCTransactionParty> parties = new ArrayList<BCTransactionParty>();

    @Valid
    @JsonProperty
    private List<BCLeg> transportLegs = new ArrayList<BCLeg>();

    @Valid
    @JsonProperty
    private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

    @Valid
    @JsonProperty
    private List<BCEquipment> equipments = new ArrayList<BCEquipment>();


    @JsonIgnore
    public void addPartyWithAccess(PartyIdentifier partyIdentifier) {
        if (this.partiesWithAccess == null) {
            this.partiesWithAccess = new ArrayList<PartyIdentifier>();
        }
        this.partiesWithAccess.add(partyIdentifier);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<BCTransactionParty> getSinglePartyOfType(PartyRole pr) {
        return getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getPartyID(PartyRole pr) {
        return getSinglePartyOfType(pr).map(x -> x.getPartyINTTRACompanyId()).orElse(null);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getCarrierId() {
        return getPartyID(PartyRole.Carrier);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getShipperId() {
        return getPartyID(PartyRole.Shipper);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getForwarderId() {
        return getPartyID(PartyRole.Forwarder);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getBookerId() {
        return getPartyID(PartyRole.Booker);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public Party getCarrier() {
        Optional<BCTransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }


    @DynamoDBIgnore
    @JsonIgnore
    public Party getBooker() {
        Optional<BCTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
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

    public void addTransactionParties(BCTransactionParty party) {
        if (this.parties == null) {
            this.parties = new ArrayList<BCTransactionParty>();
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

    public void addTransactionLocation(BCTransactionLocation bcTransactionLocation) {
        if (this.transactionLocations == null) {
            this.transactionLocations = new ArrayList<BCTransactionLocation>();
        }
        this.transactionLocations.add(bcTransactionLocation);
    }

    public void addGeneralComment(String comment) {
        if (this.generalComments == null) {
            this.generalComments = new ArrayList<String>();
        }
        this.generalComments.add(comment);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public List<LocationIdentifier> getTransactionLocationIdentifiers() {
        if (this.transactionLocations == null) {
            return null;
        }
        return this.transactionLocations
            .stream()
            .map(
                trn ->
                    new LocationIdentifier(
                        trn.getLocationType().getLocationType(),
                        trn.getIdentifierType(),
                        trn.getIdentifierValue()))
            .collect(Collectors.toList());
    }

    @Override
    @JsonIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties.stream().map(party -> getTransactionParty(party)).collect(Collectors.toList());
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getParty(PartyRole partyRole) {
        Optional<BCTransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @JsonIgnore
    private TransactionParty getTransactionParty(BCTransactionParty requestParty){
        TransactionParty resultParty = new TransactionParty(
            requestParty.getPartyRole().toString(),
            requestParty.getPartyINTTRACompanyId(),
            requestParty.getPartyAlias(),
            requestParty.getPartyName(),
            requestParty.getDunsNumber(),
            requestParty.getPassThroughCode(),
            requestParty.getAddress(),
            requestParty.getContacts()
        );

        return resultParty;
    }
}
