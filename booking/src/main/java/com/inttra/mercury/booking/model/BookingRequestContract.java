package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.util.StringListPattern;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class BookingRequestContract implements Contract {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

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
    private String inttraReference;

    //@JsonProperty
    //private String bookingId;

    @JsonProperty
    private String carrierReferenceNumber;

    @JsonProperty
    @Size(max = 35, message = ERROR_999990)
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
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> customerChangeSummary = new ArrayList<String>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> routingInstructions = new ArrayList<String>();

    @Valid
    @JsonProperty
    private List<Location> transactionLocations = new ArrayList<Location>();

    @Valid
    @JsonProperty
    private List<BRReference> references = new ArrayList<>();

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
    
    @JsonProperty
    private boolean notifyMe;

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
        return this.getBookingState();
    }
    
    @JsonProperty("bookingState")
    private void unConvert(String value) {
        if (value == null) {
            this.bookingState = null;
        }
        try {
            this.bookingState = BookingState.valueOf(value);
        } catch (IllegalArgumentException e) {
            switch (value) {
                case "BookingRequest":
                    this.bookingState = BookingState.REQUEST;
                    break;
                case "BookingAmendment":
                    this.bookingState = BookingState.AMEND;
                    break;
                case "BookingCancelled":
                    this.bookingState = BookingState.CANCEL;
                    break;
                default:
                    // Allow for invalid value enum validation will capture this.
                    // TODO ensure API based calls also run enum validations. 
                    this.bookingState = null;
            }
        }
    }

    @JsonProperty("bookingState")
    private String convert() {
        return (bookingState == null) ? "" : bookingState.name();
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

    public void addCustomerChangeSummary(String changeSummary) {
        if (this.customerChangeSummary == null) {
            this.customerChangeSummary = new ArrayList<String>();
        }
        this.customerChangeSummary.add(changeSummary);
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

    /**
     * used by email
     */
    @JsonIgnore
    @DynamoDBIgnore
    public List<Charge> getAllCharges() {
        return parties.stream()
            .map(party -> party.getCharges())
            .flatMap(List::stream)
            .collect(Collectors.toList());
    }
}
