package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRACommon.Types.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
public class BookingRequestContract {

  private String senderID;

  private String payloadID;

  private DateFormat dateTimeStampFormat;

  private String dateTimeStamp;

  private String contractVersion;

  private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

  private String inttraReference;

  private String currentVersionIdentifier;

  private BigInteger transactionSequence;

  private BookingRequestStateType bookingState;

  private String bookingId; // Check this.

  private String carrierReferenceNumber; // Check this.

  private String shipmentId; // Check this.

  private Date messageDate;

  private Date creationDate;

  private Contact transactionContact;

  private List<String> generalComments = new ArrayList<String>();

  private List<String> routingInstructions = new ArrayList<String>();

  private BigInteger totalEquipmentCount;

  private BigInteger totalPackageCount;

  private WeightType totalGrossWeightType;

  private BigDecimal totalGrossWeightValue;

  private VolumeType totalGrossVolumeType;

  private BigDecimal totalGrossVolumeValue;

  private Boolean cargoHazardousIndicator;

  private Boolean cargoControlledEnvironmentIndicator;

  private Boolean cargoEnvironmentalPollutantIndicator;

  private Boolean cargoOutofGaugeIndicator;

  private MoveType moveType;

  private ServiceType serviceType;

  private List<BRTransactionLocation> brTransactionLocations =
      new ArrayList<BRTransactionLocation>();

  private List<BRCharge> charges = new ArrayList<BRCharge>();

  private ManifestFiler complianceDetails;

  private List<BRReference> references = new ArrayList<BRReference>();

  private List<BRTransactionParty> parties = new ArrayList<BRTransactionParty>();

  private List<BRLeg> transportLegs = new ArrayList<BRLeg>();

  private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

  private List<BREquipment> equipments = new ArrayList<BREquipment>();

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
    if (this.brTransactionLocations == null) {
      this.brTransactionLocations = new ArrayList<BRTransactionLocation>();
    }
    this.brTransactionLocations.add(brTransactionLocation);
  }

  public void addGeneralComment(String comment) {
    if (this.generalComments == null) {
      this.generalComments = new ArrayList<String>();
    }
    this.generalComments.add(comment);
  }

  public void addroutingInstruction(String routingInstruction) {
    if (this.routingInstructions == null) {
      this.routingInstructions = new ArrayList<String>();
    }
    this.routingInstructions.add(routingInstruction);
  }

  public void addPartyWithAccess(PartyIdentifier partyIdentifier) {
    if (this.partiesWithAccess == null) {
      this.partiesWithAccess = new ArrayList<PartyIdentifier>();
    }
    this.partiesWithAccess.add(partyIdentifier);
  }

  @DynamoDBIgnore
  public Optional<BRTransactionParty> getSinglePartyOfType(BRTransactionPartyRole pr) {
    return parties.stream().filter(x -> x.getRole() == pr).findFirst();
  }

  public String getPartyID(BRTransactionPartyRole pr) {
    return getSinglePartyOfType(pr)
        .filter(x -> x.getPartyIdentifierType() == PartyIdentifierType.INTTRACompanyID)
        .map(x -> x.getPartyIdentifierValue())
        .orElse(null);
  }

  @DynamoDBIgnore
  @JsonIgnore
  public String getCarrierId() {
    return getPartyID(BRTransactionPartyRole.Carrier);
  }

  @DynamoDBIgnore
  public String getShipperId() {
    return getPartyID(BRTransactionPartyRole.Shipper);
  }

  @DynamoDBIgnore
  public String getForwarderId() {
    return getPartyID(BRTransactionPartyRole.Forwarder);
  }

  @DynamoDBIgnore
  public String getSubmitterId() {
    return getPartyID(BRTransactionPartyRole.Booker);
  }
}
