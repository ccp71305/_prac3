package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@DynamoDBDocument
@NoArgsConstructor
public class BookingRequestContract implements Contract {

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    private BookingRequestStateType bookingState;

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

    //@JsonProperty
    //private String bookingId;

    @JsonProperty
    private String carrierReferenceNumber;

    @JsonProperty
    private String shipmentId;

    @JsonProperty
    @Valid
    private Contact transactionContact;

    @JsonProperty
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
    private Boolean cargoHazardousIndicator;

    @JsonProperty
    private Boolean cargoControlledEnvironmentIndicator;

    @JsonProperty
    private Boolean cargoEnvironmentalPollutantIndicator;

    @JsonProperty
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
    private List<Location> transactionLocations
        = new ArrayList<Location>();

    @Valid
    @JsonProperty
    private List<BRReference> references = new ArrayList<BRReference>();

    @Valid
    @JsonProperty
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();

    @Valid
    @JsonProperty
    private List<Leg> transportLegs = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

    @Valid
    @JsonProperty
    private List<Equipment> equipments = new ArrayList<>();

    @JsonProperty
    private boolean perContainerReleaseFlag;

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<TransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.parties.stream().filter(x -> x.calcPartyRole() == pr).findFirst();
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

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public BookingState getBookingStateValue() {
        return this.getBookingState().getValue();
    }


    @DynamoDBIgnore
    @JsonIgnore
    public List<TransactionParty> getPartyList()
    {
        return this.parties;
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

    public void addTransactionParty(TransactionParty transactionParty) {
        if (this.parties == null) {
            this.parties = new ArrayList<TransactionParty>();
        }
        this.parties.add(transactionParty);
    }

    public void addTransportLeg(Leg leg) {
        if (this.transportLegs == null) {
            this.transportLegs = new ArrayList<>();
        }
        this.transportLegs.add(leg);
    }

    public void addCargoLine(CargoLine cargoLine) {
        if (this.cargoLines == null) {
            this.cargoLines = new ArrayList<CargoLine>();
        }
        this.cargoLines.add(cargoLine);
    }

    public void addEquipment(Equipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<Equipment>();
        }
        this.equipments.add(equipment);
    }

    public void addTransactionLocation(Location transactionLocation) {
        if (this.transactionLocations == null) {
            this.transactionLocations = new ArrayList<Location>();
        }
        this.transactionLocations.add(transactionLocation);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public TransactionParty getParty(PartyRole partyRole) {
        Optional<TransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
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

    @Override
    public List<Equipment> calcEquipment(){
        return new ArrayList<>(Optional.ofNullable(this.equipments)
                .orElse(Collections.emptyList()));
    }

    public BookingRequestStateType getBookingState() {
        return this.bookingState;
    }

    public String getSenderID() {
        return this.senderID;
    }

    public String getPayloadID() {
        return this.payloadID;
    }

    public Date getMessageDate() {
        return this.messageDate;
    }

    public Date getCreationDate() {
        return this.creationDate;
    }

    public String getInttraReference() {
        return this.inttraReference;
    }

    public String getCarrierReferenceNumber() {
        return this.carrierReferenceNumber;
    }

    public String getShipmentId() {
        return this.shipmentId;
    }

    public Contact getTransactionContact() {
        return this.transactionContact;
    }

    public String getContractVersion() {
        return this.contractVersion;
    }

    public BigInteger getTotalEquipmentCount() {
        return this.totalEquipmentCount;
    }

    public BigInteger getTotalPackageCount() {
        return this.totalPackageCount;
    }

    public Weight getTotalGrossWeight() {
        return this.totalGrossWeight;
    }

    public Volume getTotalGrossVolume() {
        return this.totalGrossVolume;
    }

    public Boolean getCargoHazardousIndicator() {
        return this.cargoHazardousIndicator;
    }

    public Boolean getCargoControlledEnvironmentIndicator() {
        return this.cargoControlledEnvironmentIndicator;
    }

    public Boolean getCargoEnvironmentalPollutantIndicator() {
        return this.cargoEnvironmentalPollutantIndicator;
    }

    public Boolean getCargoOutofGaugeIndicator() {
        return this.cargoOutofGaugeIndicator;
    }

    public MoveType getMoveType() {
        return this.moveType;
    }

    public ServiceType getServiceType() {
        return this.serviceType;
    }

    public ManifestFiler getComplianceDetails() {
        return this.complianceDetails;
    }

    public List<String> getGeneralComments() {
        return this.generalComments;
    }

    public List<String> getRoutingInstructions() {
        return this.routingInstructions;
    }

    public List<Location> getTransactionLocations() {
        return this.transactionLocations;
    }

    public List<BRReference> getReferences() {
        return this.references;
    }

    public List<TransactionParty> getParties() {
        return this.parties;
    }

    public List<Leg> getTransportLegs() {
        return this.transportLegs;
    }

    public List<CargoLine> getCargoLines() {
        return this.cargoLines;
    }

    public List<Equipment> getEquipments() {
        return this.equipments;
    }

    public boolean isPerContainerReleaseFlag() {
        return this.perContainerReleaseFlag;
    }

    public void setBookingState(BookingRequestStateType bookingState) {
        this.bookingState = bookingState;
    }

    public void setSenderID(String senderID) {
        this.senderID = senderID;
    }

    public void setPayloadID(String payloadID) {
        this.payloadID = payloadID;
    }

    public void setMessageDate(Date messageDate) {
        this.messageDate = messageDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public void setInttraReference(String inttraReference) {
        this.inttraReference = inttraReference;
    }

    public void setCarrierReferenceNumber(String carrierReferenceNumber) {
        this.carrierReferenceNumber = carrierReferenceNumber;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    public void setTransactionContact(Contact transactionContact) {
        this.transactionContact = transactionContact;
    }

    public void setContractVersion(String contractVersion) {
        this.contractVersion = contractVersion;
    }

    public void setTotalEquipmentCount(BigInteger totalEquipmentCount) {
        this.totalEquipmentCount = totalEquipmentCount;
    }

    public void setTotalPackageCount(BigInteger totalPackageCount) {
        this.totalPackageCount = totalPackageCount;
    }

    public void setTotalGrossWeight(Weight totalGrossWeight) {
        this.totalGrossWeight = totalGrossWeight;
    }

    public void setTotalGrossVolume(Volume totalGrossVolume) {
        this.totalGrossVolume = totalGrossVolume;
    }

    public void setCargoHazardousIndicator(Boolean cargoHazardousIndicator) {
        this.cargoHazardousIndicator = cargoHazardousIndicator;
    }

    public void setCargoControlledEnvironmentIndicator(Boolean cargoControlledEnvironmentIndicator) {
        this.cargoControlledEnvironmentIndicator = cargoControlledEnvironmentIndicator;
    }

    public void setCargoEnvironmentalPollutantIndicator(Boolean cargoEnvironmentalPollutantIndicator) {
        this.cargoEnvironmentalPollutantIndicator = cargoEnvironmentalPollutantIndicator;
    }

    public void setCargoOutofGaugeIndicator(Boolean cargoOutofGaugeIndicator) {
        this.cargoOutofGaugeIndicator = cargoOutofGaugeIndicator;
    }

    public void setMoveType(MoveType moveType) {
        this.moveType = moveType;
    }

    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType;
    }

    public void setComplianceDetails(ManifestFiler complianceDetails) {
        this.complianceDetails = complianceDetails;
    }

    public void setGeneralComments(List<String> generalComments) {
        this.generalComments = generalComments;
    }

    public void setRoutingInstructions(List<String> routingInstructions) {
        this.routingInstructions = routingInstructions;
    }

    public void setTransactionLocations(List<Location> transactionLocations) {
        this.transactionLocations = transactionLocations;
    }

    public void setReferences(List<BRReference> references) {
        this.references = references;
    }

    public void setParties(List<TransactionParty> parties) {
        this.parties = parties;
    }

    public void setTransportLegs(List<Leg> transportLegs) {
        this.transportLegs = transportLegs;
    }

    public void setCargoLines(List<CargoLine> cargoLines) {
        this.cargoLines = cargoLines;
    }

    public void setEquipments(List<Equipment> equipments) {
        this.equipments = equipments;
    }

    public void setPerContainerReleaseFlag(boolean perContainerReleaseFlag) {
        this.perContainerReleaseFlag = perContainerReleaseFlag;
    }

    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof BookingRequestContract)) return false;
        final BookingRequestContract other = (BookingRequestContract) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$bookingState = this.getBookingState();
        final Object other$bookingState = other.getBookingState();
        if (this$bookingState == null ? other$bookingState != null : !this$bookingState.equals(other$bookingState))
            return false;
        final Object this$senderID = this.getSenderID();
        final Object other$senderID = other.getSenderID();
        if (this$senderID == null ? other$senderID != null : !this$senderID.equals(other$senderID)) return false;
        final Object this$payloadID = this.getPayloadID();
        final Object other$payloadID = other.getPayloadID();
        if (this$payloadID == null ? other$payloadID != null : !this$payloadID.equals(other$payloadID)) return false;
        final Object this$messageDate = this.getMessageDate();
        final Object other$messageDate = other.getMessageDate();
        if (this$messageDate == null ? other$messageDate != null : !this$messageDate.equals(other$messageDate))
            return false;
        final Object this$creationDate = this.getCreationDate();
        final Object other$creationDate = other.getCreationDate();
        if (this$creationDate == null ? other$creationDate != null : !this$creationDate.equals(other$creationDate))
            return false;
        final Object this$inttraReference = this.getInttraReference();
        final Object other$inttraReference = other.getInttraReference();
        if (this$inttraReference == null ? other$inttraReference != null : !this$inttraReference.equals(other$inttraReference))
            return false;
        final Object this$carrierReferenceNumber = this.getCarrierReferenceNumber();
        final Object other$carrierReferenceNumber = other.getCarrierReferenceNumber();
        if (this$carrierReferenceNumber == null ? other$carrierReferenceNumber != null : !this$carrierReferenceNumber.equals(other$carrierReferenceNumber))
            return false;
        final Object this$shipmentId = this.getShipmentId();
        final Object other$shipmentId = other.getShipmentId();
        if (this$shipmentId == null ? other$shipmentId != null : !this$shipmentId.equals(other$shipmentId))
            return false;
        final Object this$transactionContact = this.getTransactionContact();
        final Object other$transactionContact = other.getTransactionContact();
        if (this$transactionContact == null ? other$transactionContact != null : !this$transactionContact.equals(other$transactionContact))
            return false;
        final Object this$contractVersion = this.getContractVersion();
        final Object other$contractVersion = other.getContractVersion();
        if (this$contractVersion == null ? other$contractVersion != null : !this$contractVersion.equals(other$contractVersion))
            return false;
        final Object this$totalEquipmentCount = this.getTotalEquipmentCount();
        final Object other$totalEquipmentCount = other.getTotalEquipmentCount();
        if (this$totalEquipmentCount == null ? other$totalEquipmentCount != null : !this$totalEquipmentCount.equals(other$totalEquipmentCount))
            return false;
        final Object this$totalPackageCount = this.getTotalPackageCount();
        final Object other$totalPackageCount = other.getTotalPackageCount();
        if (this$totalPackageCount == null ? other$totalPackageCount != null : !this$totalPackageCount.equals(other$totalPackageCount))
            return false;
        final Object this$totalGrossWeight = this.getTotalGrossWeight();
        final Object other$totalGrossWeight = other.getTotalGrossWeight();
        if (this$totalGrossWeight == null ? other$totalGrossWeight != null : !this$totalGrossWeight.equals(other$totalGrossWeight))
            return false;
        final Object this$totalGrossVolume = this.getTotalGrossVolume();
        final Object other$totalGrossVolume = other.getTotalGrossVolume();
        if (this$totalGrossVolume == null ? other$totalGrossVolume != null : !this$totalGrossVolume.equals(other$totalGrossVolume))
            return false;
        final Object this$cargoHazardousIndicator = this.getCargoHazardousIndicator();
        final Object other$cargoHazardousIndicator = other.getCargoHazardousIndicator();
        if (this$cargoHazardousIndicator == null ? other$cargoHazardousIndicator != null : !this$cargoHazardousIndicator.equals(other$cargoHazardousIndicator))
            return false;
        final Object this$cargoControlledEnvironmentIndicator = this.getCargoControlledEnvironmentIndicator();
        final Object other$cargoControlledEnvironmentIndicator = other.getCargoControlledEnvironmentIndicator();
        if (this$cargoControlledEnvironmentIndicator == null ? other$cargoControlledEnvironmentIndicator != null : !this$cargoControlledEnvironmentIndicator.equals(other$cargoControlledEnvironmentIndicator))
            return false;
        final Object this$cargoEnvironmentalPollutantIndicator = this.getCargoEnvironmentalPollutantIndicator();
        final Object other$cargoEnvironmentalPollutantIndicator = other.getCargoEnvironmentalPollutantIndicator();
        if (this$cargoEnvironmentalPollutantIndicator == null ? other$cargoEnvironmentalPollutantIndicator != null : !this$cargoEnvironmentalPollutantIndicator.equals(other$cargoEnvironmentalPollutantIndicator))
            return false;
        final Object this$cargoOutofGaugeIndicator = this.getCargoOutofGaugeIndicator();
        final Object other$cargoOutofGaugeIndicator = other.getCargoOutofGaugeIndicator();
        if (this$cargoOutofGaugeIndicator == null ? other$cargoOutofGaugeIndicator != null : !this$cargoOutofGaugeIndicator.equals(other$cargoOutofGaugeIndicator))
            return false;
        final Object this$moveType = this.getMoveType();
        final Object other$moveType = other.getMoveType();
        if (this$moveType == null ? other$moveType != null : !this$moveType.equals(other$moveType)) return false;
        final Object this$serviceType = this.getServiceType();
        final Object other$serviceType = other.getServiceType();
        if (this$serviceType == null ? other$serviceType != null : !this$serviceType.equals(other$serviceType))
            return false;
        final Object this$complianceDetails = this.getComplianceDetails();
        final Object other$complianceDetails = other.getComplianceDetails();
        if (this$complianceDetails == null ? other$complianceDetails != null : !this$complianceDetails.equals(other$complianceDetails))
            return false;
        final Object this$generalComments = this.getGeneralComments();
        final Object other$generalComments = other.getGeneralComments();
        if (this$generalComments == null ? other$generalComments != null : !this$generalComments.equals(other$generalComments))
            return false;
        final Object this$routingInstructions = this.getRoutingInstructions();
        final Object other$routingInstructions = other.getRoutingInstructions();
        if (this$routingInstructions == null ? other$routingInstructions != null : !this$routingInstructions.equals(other$routingInstructions))
            return false;
        final Object this$transactionLocations = this.getTransactionLocations();
        final Object other$transactionLocations = other.getTransactionLocations();
        if (this$transactionLocations == null ? other$transactionLocations != null : !this$transactionLocations.equals(other$transactionLocations))
            return false;
        final Object this$references = this.getReferences();
        final Object other$references = other.getReferences();
        if (this$references == null ? other$references != null : !this$references.equals(other$references))
            return false;
        final Object this$parties = this.getParties();
        final Object other$parties = other.getParties();
        if (this$parties == null ? other$parties != null : !this$parties.equals(other$parties)) return false;
        final Object this$transportLegs = this.getTransportLegs();
        final Object other$transportLegs = other.getTransportLegs();
        if (this$transportLegs == null ? other$transportLegs != null : !this$transportLegs.equals(other$transportLegs))
            return false;
        final Object this$cargoLines = this.getCargoLines();
        final Object other$cargoLines = other.getCargoLines();
        if (this$cargoLines == null ? other$cargoLines != null : !this$cargoLines.equals(other$cargoLines))
            return false;
        final Object this$equipments = this.getEquipments();
        final Object other$equipments = other.getEquipments();
        if (this$equipments == null ? other$equipments != null : !this$equipments.equals(other$equipments))
            return false;
        if (this.isPerContainerReleaseFlag() != other.isPerContainerReleaseFlag()) return false;
        return true;
    }

    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $bookingState = this.getBookingState();
        result = result * PRIME + ($bookingState == null ? 43 : $bookingState.hashCode());
        final Object $senderID = this.getSenderID();
        result = result * PRIME + ($senderID == null ? 43 : $senderID.hashCode());
        final Object $payloadID = this.getPayloadID();
        result = result * PRIME + ($payloadID == null ? 43 : $payloadID.hashCode());
        final Object $messageDate = this.getMessageDate();
        result = result * PRIME + ($messageDate == null ? 43 : $messageDate.hashCode());
        final Object $creationDate = this.getCreationDate();
        result = result * PRIME + ($creationDate == null ? 43 : $creationDate.hashCode());
        final Object $inttraReference = this.getInttraReference();
        result = result * PRIME + ($inttraReference == null ? 43 : $inttraReference.hashCode());
        final Object $carrierReferenceNumber = this.getCarrierReferenceNumber();
        result = result * PRIME + ($carrierReferenceNumber == null ? 43 : $carrierReferenceNumber.hashCode());
        final Object $shipmentId = this.getShipmentId();
        result = result * PRIME + ($shipmentId == null ? 43 : $shipmentId.hashCode());
        final Object $transactionContact = this.getTransactionContact();
        result = result * PRIME + ($transactionContact == null ? 43 : $transactionContact.hashCode());
        final Object $contractVersion = this.getContractVersion();
        result = result * PRIME + ($contractVersion == null ? 43 : $contractVersion.hashCode());
        final Object $totalEquipmentCount = this.getTotalEquipmentCount();
        result = result * PRIME + ($totalEquipmentCount == null ? 43 : $totalEquipmentCount.hashCode());
        final Object $totalPackageCount = this.getTotalPackageCount();
        result = result * PRIME + ($totalPackageCount == null ? 43 : $totalPackageCount.hashCode());
        final Object $totalGrossWeight = this.getTotalGrossWeight();
        result = result * PRIME + ($totalGrossWeight == null ? 43 : $totalGrossWeight.hashCode());
        final Object $totalGrossVolume = this.getTotalGrossVolume();
        result = result * PRIME + ($totalGrossVolume == null ? 43 : $totalGrossVolume.hashCode());
        final Object $cargoHazardousIndicator = this.getCargoHazardousIndicator();
        result = result * PRIME + ($cargoHazardousIndicator == null ? 43 : $cargoHazardousIndicator.hashCode());
        final Object $cargoControlledEnvironmentIndicator = this.getCargoControlledEnvironmentIndicator();
        result = result * PRIME + ($cargoControlledEnvironmentIndicator == null ? 43 : $cargoControlledEnvironmentIndicator.hashCode());
        final Object $cargoEnvironmentalPollutantIndicator = this.getCargoEnvironmentalPollutantIndicator();
        result = result * PRIME + ($cargoEnvironmentalPollutantIndicator == null ? 43 : $cargoEnvironmentalPollutantIndicator.hashCode());
        final Object $cargoOutofGaugeIndicator = this.getCargoOutofGaugeIndicator();
        result = result * PRIME + ($cargoOutofGaugeIndicator == null ? 43 : $cargoOutofGaugeIndicator.hashCode());
        final Object $moveType = this.getMoveType();
        result = result * PRIME + ($moveType == null ? 43 : $moveType.hashCode());
        final Object $serviceType = this.getServiceType();
        result = result * PRIME + ($serviceType == null ? 43 : $serviceType.hashCode());
        final Object $complianceDetails = this.getComplianceDetails();
        result = result * PRIME + ($complianceDetails == null ? 43 : $complianceDetails.hashCode());
        final Object $generalComments = this.getGeneralComments();
        result = result * PRIME + ($generalComments == null ? 43 : $generalComments.hashCode());
        final Object $routingInstructions = this.getRoutingInstructions();
        result = result * PRIME + ($routingInstructions == null ? 43 : $routingInstructions.hashCode());
        final Object $transactionLocations = this.getTransactionLocations();
        result = result * PRIME + ($transactionLocations == null ? 43 : $transactionLocations.hashCode());
        final Object $references = this.getReferences();
        result = result * PRIME + ($references == null ? 43 : $references.hashCode());
        final Object $parties = this.getParties();
        result = result * PRIME + ($parties == null ? 43 : $parties.hashCode());
        final Object $transportLegs = this.getTransportLegs();
        result = result * PRIME + ($transportLegs == null ? 43 : $transportLegs.hashCode());
        final Object $cargoLines = this.getCargoLines();
        result = result * PRIME + ($cargoLines == null ? 43 : $cargoLines.hashCode());
        final Object $equipments = this.getEquipments();
        result = result * PRIME + ($equipments == null ? 43 : $equipments.hashCode());
        result = result * PRIME + (this.isPerContainerReleaseFlag() ? 79 : 97);
        return result;
    }

    protected boolean canEqual(Object other) {
        return other instanceof BookingRequestContract;
    }

    public String toString() {
        return "BookingRequestContract(bookingState=" + this.getBookingState() + ", senderID=" + this.getSenderID() + ", payloadID=" + this.getPayloadID() + ", messageDate=" + this.getMessageDate() + ", creationDate=" + this.getCreationDate() + ", inttraReference=" + this.getInttraReference() + ", carrierReferenceNumber=" + this.getCarrierReferenceNumber() + ", shipmentId=" + this.getShipmentId() + ", transactionContact=" + this.getTransactionContact() + ", contractVersion=" + this.getContractVersion() + ", totalEquipmentCount=" + this.getTotalEquipmentCount() + ", totalPackageCount=" + this.getTotalPackageCount() + ", totalGrossWeight=" + this.getTotalGrossWeight() + ", totalGrossVolume=" + this.getTotalGrossVolume() + ", cargoHazardousIndicator=" + this.getCargoHazardousIndicator() + ", cargoControlledEnvironmentIndicator=" + this.getCargoControlledEnvironmentIndicator() + ", cargoEnvironmentalPollutantIndicator=" + this.getCargoEnvironmentalPollutantIndicator() + ", cargoOutofGaugeIndicator=" + this.getCargoOutofGaugeIndicator() + ", moveType=" + this.getMoveType() + ", serviceType=" + this.getServiceType() + ", complianceDetails=" + this.getComplianceDetails() + ", generalComments=" + this.getGeneralComments() + ", routingInstructions=" + this.getRoutingInstructions() + ", transactionLocations=" + this.getTransactionLocations() + ", references=" + this.getReferences() + ", parties=" + this.getParties() + ", transportLegs=" + this.getTransportLegs() + ", cargoLines=" + this.getCargoLines() + ", equipments=" + this.getEquipments() + ", perContainerReleaseFlag=" + this.isPerContainerReleaseFlag() + ")";
    }
}
