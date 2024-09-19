package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOffer;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@DynamoDBDocument
@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for REQUEST and AMEND booking.")
public class BookingRequestContract implements Contract {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @Valid
    @DynamoDBTypeConverted(converter = BookingStateConverter.class)
    @ApiModelProperty(value = "Only REQUEST and AMEND are valid.")
    private BookingState bookingState;

    @JsonProperty
    @ApiModelProperty(value ="Not used - Provided in authentication")
    private String senderID;

    @JsonProperty
    @ApiModelProperty(value ="Display correct identifying information of the inbound transaction being acknowledged in APERAK notification. \n" +
        "(For EDIFACT, Interchange Control Number and Transaction Control Number are concatenated with an \"_\" in the middle, \n" +
        "For XML, this will be the DocumentIdentifier ")
    private String payloadID;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(readOnly = true, value ="Submitted channel")
    private Channel channel;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Date of the API message (CCYYMMDD and CCYYMMDDHHMM only formats acceptable)")
    private Date messageDate;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Date of transaction described in the payload (CCYYMMDD and CCYYMMDDHHMM only formats acceptable)")
    private Date creationDate;

    @JsonProperty
    @ApiModelProperty(readOnly = true, value = "to identify a booking lifecycle (Ex. The reference will be auto generated when request new booking and used for Amend later)")
    private String inttraReference;

    @JsonProperty
    @ApiModelProperty(value = "OCBN - Only usable for SMBN on request, can be provided for amend; SMBN on request - carrier booking number on amend")
    private String carrierReferenceNumber;

    @JsonProperty
    @Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Shipper's ID - what shipper uses internally to identify a request")
    private String shipmentId;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Contact about the API message - not the contact about the transaction in the API message - company contact - whoever's making the request")
    private Contact transactionContact;

    @JsonProperty
    @ApiModelProperty(value = "Not used")
    private String contractVersion;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Not used")
    private BigInteger totalEquipmentCount;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Not used")
    private BigInteger totalPackageCount;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Not used")
    private Weight totalGrossWeight;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Not used")
    private Volume totalGrossVolume;

    @JsonProperty
    @ApiModelProperty(value = "Indicates whether transaction includes at least item of hazardous cargo")
    private Boolean cargoHazardousIndicator;

    @JsonProperty
    @ApiModelProperty(value = "If controlled temperature settings are provided in the transaction, this is true - temp, humidity and air flow")
    private Boolean cargoControlledEnvironmentIndicator;

    @JsonProperty
    @ApiModelProperty(value = "Qualifier of haz - if the cargo is haz - pollutant or severe pollutant")
    private Boolean cargoEnvironmentalPollutantIndicator;

    @JsonProperty
    @ApiModelProperty(value = "If out of gauge details follow, this must be true")
    private Boolean cargoOutofGaugeIndicator;
    
    @JsonProperty
    @ApiModelProperty(value = "Indicator For RollOnRollOff cargo")
    private Boolean cargoRoRoIndicator;
    
    @JsonProperty
    @ApiModelProperty(value = "Indicator For BreakBulk cargo")
    private Boolean cargoBreakBulkIndicator;    

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    @ApiModelProperty(required = true)
    private MoveType moveType;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    @ApiModelProperty(value = "Indicates full container load or less than container load")
    private ServiceType serviceType;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Indicates who files the manifest; Use ManifestFiler model CUSTOMER or Carrier_NVO - If carrier, ID is SCAC (required)- CUSTOMER no ID required")
    private ManifestFiler complianceDetails;

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> customerChangeSummary = new ArrayList<String>();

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
    
    @JsonProperty
    private String globalId;

    @JsonProperty
    private String spotRateId;
    
    @JsonProperty
    private String numberOfSeaWayBills;

    public void setCargoLines(List<CargoLine> cargoLines) {
        if (cargoLines != null) {
            cargoLines.forEach(x -> {
                        if (x.getOuterPackage() != null) {
                            if (x.getOuterPackage().getPackageDetails() != null) {
                                PackageDetails packageDetail = x.getOuterPackage().getPackageDetails();
                                packageDetail.setLineNumber(x.getLineNumber());
                                this.packageDetails.add(packageDetail);
                            }
                        }
                    }
            );
        }
    }

    @Valid
    @JsonProperty
    private List<PackageDetails> packageDetails = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<Equipment> equipments = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<ValueAddedServiceOffer> valueAddedServiceOffers = new ArrayList<>();


    @JsonProperty
    @ApiModelProperty(value = "If true - Carrier can confirm at container level - split")
    private boolean perContainerReleaseFlag;
    
    @JsonProperty
    @ApiModelProperty(value = "Not used")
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
    public String getSenderID() {
        return senderID;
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

    @Override
    public List<PackageDetails> calcPackageDetails() {
        return this.packageDetails != null ? this.packageDetails : Collections.emptyList();
    }


    /**
     * used by email
     */
    @JsonIgnore
    @DynamoDBIgnore
    public List<Charge> getAllCharges() {
        return parties.stream()
            .map(party -> party.getCharges())
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .collect(Collectors.toList());
    }

    @JsonProperty
    private List<String> routingInstructions = new ArrayList<String>();//added for SO

    @JsonProperty
    private String source;

    @JsonProperty
    private boolean viaExternalLink;
}
