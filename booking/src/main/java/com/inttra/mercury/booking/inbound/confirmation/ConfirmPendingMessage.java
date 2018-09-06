package com.inttra.mercury.booking.inbound.confirmation;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.Size;

import com.inttra.mercury.booking.util.StringListPattern;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class ConfirmPendingMessage implements Contract {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @DynamoDBTypeConvertedEnum
    @JsonProperty
    @Valid
    private BookingState bookingState;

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
    @Valid
    private Date vgmDueDate;

    @JsonProperty
    private String inttraReference;
    
    @JsonProperty
    @Valid
    private BookingResponseType bookingResponseType;

    @Valid
    @JsonProperty
    private String carrierReferenceNumber;
    
    @JsonProperty
    @Valid
    private Date siDueDate;

    @Valid
    @JsonProperty
    private Contact transactionContact;

    @Valid
    @JsonProperty
    private Boolean cargoHazardousIndicator;

    @Valid
    @JsonProperty
    private Boolean cargoControlledEnvironmentIndicator;

    @Valid
    @JsonProperty
    private Boolean cargoEnvironmentalPollutantIndicator;

    @Valid
    @JsonProperty
    private Boolean cargoOutofGaugeIndicator;

    @JsonProperty
    @Valid
    private MoveType moveType;

    @JsonProperty
    @Valid
    private List<BCPendingReasonType> pendingReason;

    @JsonProperty
    @Valid
    @Size(max = 1024, message = ERROR_999990)
    private String pendingDescription;

    @Valid
    @JsonProperty
    private ManifestFiler complianceDetails;

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> generalComments = new ArrayList<>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> carrierCommoditySummary = new ArrayList<>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> carrierHazardousSummary = new ArrayList<>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> vesselRateOfExchange = new ArrayList<>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> carrierTermsAndConditions = new ArrayList<>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> carrierReasonForChange = new ArrayList<>();

    @Valid
    @JsonProperty
    private Split splitDetails;

    @Valid
    @JsonProperty
    private List<Location> transactionLocations = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<BCCharge> acknowledgedCharges = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<BCReference> references = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<TransactionParty> parties = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<Leg> transportLegs = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<CargoLine> cargoLines = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<Equipment> equipments = new ArrayList<>();
    
    @Valid
    @JsonProperty
    private boolean split;

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<TransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.parties.stream().filter(x -> x.calcPartyRole() == pr).findFirst();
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
        return bookingState;
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getShipmentId() {
        return null;
    }

    public void addEquipment(Equipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<>();
        }
        this.equipments.add(equipment);
    }

    public void addCargoLine(CargoLine cargoLine) {
        if (this.cargoLines == null) {
            this.cargoLines = new ArrayList<CargoLine>();
        }
        this.cargoLines.add(cargoLine);
    }

    public void addTransportLeg(Leg leg) {
        if (this.transportLegs == null) {
            this.transportLegs = new ArrayList<>();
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
        return this.parties;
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
    public void addTransactionParty(TransactionParty transactionParty) {
        if (this.parties == null) {
            this.parties = new ArrayList<>();
        }
        this.parties.add(transactionParty);
    }

    @JsonIgnore
    private TransactionParty getTransactionParty(TransactionParty requestParty){
    	TransactionParty resultParty = TransactionParty.builder()
    	.partyRole(requestParty.getPartyRole())
    	.partyINTTRACompanyId(requestParty.getPartyINTTRACompanyId())
    	.partyAlias(requestParty.getPartyAlias())
    	.partyName1(requestParty.getPartyName1())
        .partyName2(requestParty.getPartyName2())
    	.dunsNumber(requestParty.getDunsNumber())
    	.passThroughCode(requestParty.getPassThroughCode())
    	.address(requestParty.getAddress())
    	.contacts(requestParty.getContacts())
    	.partyScac(requestParty.getPartyScac())
    	.build();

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

    @Override
    public List<Equipment> calcEquipment(){
        return new ArrayList<>(Optional.ofNullable(this.equipments)
                .orElse(Collections.emptyList()));
    }
    
    @Override
    public Date calcSiDueDate() {
    	return siDueDate;
    }
    
    @Override
    public Date calcVgmDueDate() {
    	return vgmDueDate;
    }
    
    @Override
    public boolean isSplit() {
    	return split;
    }
    
    public String calcCarrierSourceBookingNumber() {
    	if (references != null) {
    		return references.stream()
    				.filter(x -> String.valueOf(BCReferenceType.CarrierSourceBookingNumber).equals(x.getReferenceType()))
    				.findFirst()
    				.map(x -> x.getReferenceValue())
    				.orElse(null);
    	}
    	return null;
    }


    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<Error> getErrors(){
        return Collections.emptyList();
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public void setErrors(List<Error> errors){
        //do nothing as there is not errors in this contract
    }
}
