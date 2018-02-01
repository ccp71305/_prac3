package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.request.artifacts.BRCharge;
import com.inttra.mercury.booking.model.request.artifacts.BREquipment;
import com.inttra.mercury.booking.model.request.artifacts.BRLeg;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionLocation;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.util.stream.Collectors;
import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class BookingRequestContract implements Contract {

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    private BookingRequestStateType bookingState;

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

    @JsonProperty
    @Valid
    private String inttraReference;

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
    private Contact transactionContact;

    @JsonProperty
    @Valid
    private String contractVersion;

    @JsonProperty
    @Valid
    private BigInteger totalEquipmentCount;

    @JsonProperty
    @Valid
    private BigInteger totalPackageCount;

    @JsonProperty
    @Valid
    private Weight totalGrossWeight;

    @JsonProperty
    @Valid
    private Volume totalGrossVolume;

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
    @DynamoDBTypeConvertedEnum
    @Valid
    private MoveType moveType;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    private ServiceType serviceType;

    @JsonProperty
    @Valid
    private ManifestFiler complianceDetails;

    @JsonProperty
    @Valid
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<String> routingInstructions = new ArrayList<String>();

    @Valid
    @JsonProperty
    private List<BRTransactionLocation> transactionLocations
        = new ArrayList<BRTransactionLocation>();

    @Valid
    @JsonProperty
    private List<BRCharge> charges = new ArrayList<BRCharge>();

    @Valid
    @JsonProperty
    private List<BRReference> references = new ArrayList<BRReference>();

    @Valid
    @JsonProperty
    private List<BRTransactionParty> parties = new ArrayList<BRTransactionParty>();

    @Valid
    @JsonProperty
    private List<BRLeg> transportLegs = new ArrayList<BRLeg>();

    @Valid
    @JsonProperty
    private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

    @Valid
    @JsonProperty
    private List<BREquipment> equipments = new ArrayList<BREquipment>();

    @JsonProperty
    @Valid
    private boolean perContainerReleaseFlag;

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<BRTransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    @DynamoDBIgnore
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

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public Party getCarrier() {
        Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getBooker() {
        Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public BookingState getBookingStateValue() {
        return this.getBookingState().getValue();
    }


    @DynamoDBIgnore
    @JsonIgnore
    public List<BRTransactionParty> getPartyList()
    {
        return this.getParties();
    }


    public void addGeneralComment(String comment) {
        if (this.generalComments == null) {
            this.generalComments = new ArrayList<String>();
        }
        this.generalComments.add(comment);
    }

    public void addRoutingInstruction(String routingInstruction) {
        if (this.routingInstructions == null) {
            this.routingInstructions = new ArrayList<String>();
        }
        this.routingInstructions.add(routingInstruction);
    }

    public void addReference(BRReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<BRReference>();
        }
        this.references.add(reference);
    }

    public void addTransactionParty(BRTransactionParty transactionParty) {
        if (this.parties == null) {
            this.parties = new ArrayList<BRTransactionParty>();
        }
        this.parties.add(transactionParty);
    }

    public void addTransportLeg(BRLeg leg) {
        if (this.transportLegs == null) {
            this.transportLegs = new ArrayList<BRLeg>();
        }
        this.transportLegs.add(leg);
    }

    public void addCargoLine(CargoLine cargoLine) {
        if (this.cargoLines == null) {
            this.cargoLines = new ArrayList<CargoLine>();
        }
        this.cargoLines.add(cargoLine);
    }

    public void addEquipment(BREquipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<BREquipment>();
        }
        this.equipments.add(equipment);
    }

    public void addCharge(BRCharge brCharge) {
        if (this.charges == null) {
            this.charges = new ArrayList<BRCharge>();
        }
        this.charges.add(brCharge);
    }

    public void addTransactionLocation(BRTransactionLocation brTransactionLocation) {
        if (this.transactionLocations == null) {
            this.transactionLocations = new ArrayList<BRTransactionLocation>();
        }
        this.transactionLocations.add(brTransactionLocation);
    }

    @JsonIgnore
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

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties.stream().map(party -> getTransactionParty(party)).collect(Collectors.toList());
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getParty(PartyRole partyRole) {
        Optional<BRTransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @JsonIgnore
    @DynamoDBIgnore
    private TransactionParty getTransactionParty(BRTransactionParty requestParty){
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
