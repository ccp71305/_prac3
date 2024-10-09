package com.inttra.mercury.booking.inbound.confirmation;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(readOnly = true, value ="Submitted channel")
    private Channel channel;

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
    @Valid
    private Date requestedDate;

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
    private boolean cargoRoRoIndicator;
    
    @Valid
    @JsonProperty    
    private boolean cargoBreakBulkIndicator;
    
    @Valid
    @JsonProperty
    private Boolean cargoOutofGaugeIndicator;

    @JsonProperty
    @Valid
    private MoveType moveType;

    @JsonProperty
    @Valid
    private ServiceType serviceType;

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
    private List<PackageDetails> packageDetails;

    @Valid
    @JsonProperty
    private List<Equipment> equipments = new ArrayList<>();
    
    @Valid
    @JsonProperty
    private boolean split;
    
    @Valid
    @JsonProperty
    private String globalId;

    @Valid
    @JsonProperty
    private boolean reinstated;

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
    @Override
    public BookingState getBookingStateValue() {
        return bookingState;
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getShipmentId() {
        if (references != null) {
            return references.stream()
                    .filter(x -> x.getReferenceType() == BCReferenceType.ShipmentID)
                    .findFirst()
                    .map(BCReference::getReferenceValue)
                    .orElse(null);
        }
        return null;
    }

    public void addEquipment(Equipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<>();
        }
        this.equipments.add(equipment);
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

    public void addReference(BCReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<BCReference>();
        }
        this.references.add(reference);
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
    public List<PackageDetails> calcPackageDetails() {
        return this.packageDetails != null ? this.packageDetails : Collections.emptyList();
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
    				.filter(x -> x.getReferenceType() == BCReferenceType.CarrierSourceBookingNumber)
    				.findFirst()
    				.map(BCReference::getReferenceValue)
    				.orElse(null);
    	}
    	return null;
    }
}
