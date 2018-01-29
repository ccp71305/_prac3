package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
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
    private BookingConfirmationStateType bookingState;

    @JsonProperty
    private String senderID;

    @JsonProperty
    private String payloadID;

    @JsonProperty
    private Date messageDate;

    @JsonProperty
    private Date creationDate;

    @Valid
    @JsonProperty
    private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    private String currentVersionIdentifier;

    @JsonProperty
    private long transactionSequence;

    @JsonProperty
    private BookingResponseType bookingResponseType;

    //@JsonProperty
    //private String bookingId;

    @JsonProperty
    private String carrierReferenceNumber;

    @JsonProperty
    private String shipmentId;

    @JsonProperty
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
    private MoveType moveType;

    @JsonProperty
    private Boolean splitIndicator;

    @JsonProperty
    private BCSplitReason splitReason;

    @JsonProperty
    private String splitSpecifics;

    @JsonProperty
    private String splitDescription;

    @JsonProperty
    private String splitParentInttraReference;

    @JsonProperty
    private BCPendingReasonType pendingReason;

    @JsonProperty
    private String pendingDescription;

    @Valid
    @JsonProperty
    private ManifestFiler complianceDetails;

    @JsonProperty
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    private List<String> carrierCommoditySummary = new ArrayList<String>();

    @JsonProperty
    private List<String> carrierHazardousSummary = new ArrayList<String>();

    @JsonProperty
    private List<String> vesselRateOfExchange = new ArrayList<String>();

    @JsonProperty
    private List<String> carrierTermsAndConditions = new ArrayList<String>();

    @JsonProperty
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


    public void addPartyWithAccess(PartyIdentifier partyIdentifier) {
        if (this.partiesWithAccess == null) {
            this.partiesWithAccess = new ArrayList<PartyIdentifier>();
        }
        this.partiesWithAccess.add(partyIdentifier);
    }

    @DynamoDBIgnore
    public Optional<BCTransactionParty> getSinglePartyOfType(PartyRole pr) {
        return getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    @DynamoDBIgnore
    public String getPartyID(PartyRole pr) {
        return getSinglePartyOfType(pr).map(x -> x.getPartyINTTRACompanyId()).orElse(null);
    }

    @Override
    @DynamoDBIgnore
    public String getCarrierId() {
        return getPartyID(PartyRole.Carrier);
    }

    @Override
    @DynamoDBIgnore
    public String getShipperId() {
        return getPartyID(PartyRole.Shipper);
    }

    @Override
    @DynamoDBIgnore
    public String getForwarderId() {
        return getPartyID(PartyRole.Forwarder);
    }

    @Override
    @DynamoDBIgnore
    public String getBookerId() {
        return getPartyID(PartyRole.Booker);
    }

    @Override
    @DynamoDBIgnore
    public Party getCarrier() {
        Optional<BCTransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }


    @DynamoDBIgnore
    public Party getBooker() {
        Optional<BCTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @DynamoDBIgnore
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

    @DynamoDBIgnore
    @JsonIgnore
    public Party getParty(PartyRole partyRole) {
        Optional<BCTransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }
}
