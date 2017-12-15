package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCPendingReasonType;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCSplitReason;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRACommon.Types.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
public class BookingConfirmContract {

  private String senderID;

  private String payloadID;

  private DateFormat dateTimeStampFormat;

  private String dateTimeStamp;

  private String contractVersion;

  private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

  private String inttraReference;

  private String currentVersionIdentifier;

  private BigInteger transactionSequence;

  private BookingConfirmationStateType bookingState;

  private BookingResponseType bookingResponseType;

  // private String bookingId; // Check this.

  // private String carrierReferenceNumber; // Check this.

  // private String shipmentId; // Check this.

  private Date messageDate;

  private Date creationDate;

  private Date siDueDate;

  private Contact transactionContact;

  private List<String> generalComments = new ArrayList<String>();

  private List<String> carrierCommoditySummary = new ArrayList<String>();

  private List<String> carrierHazardousSummary = new ArrayList<String>();

  private List<String> vesselRateOfExchange = new ArrayList<String>();

  private List<String> carrierTermsAndConditions = new ArrayList<String>();

  private List<String> carrierReasonForChange = new ArrayList<String>();

  private Boolean cargoHazardousIndicator;

  private Boolean cargoControlledEnvironmentIndicator;

  private Boolean cargoEnvironmentalPollutantIndicator;

  private Boolean cargoOutofGaugeIndicator;

  private MoveType moveType;

  private List<BCTransactionLocation> bcTransactionLocations =
      new ArrayList<BCTransactionLocation>();

  private List<BCCharge> acknowledgedCharges = new ArrayList<BCCharge>();

  private Boolean splitIndicator;

  private BCSplitReason splitReason;

  private String splitSpecifics;

  private String splitDescription;

  private String splitParentInttraReference;

  private BCPendingReasonType pendingReason;

  private String pendingDescription;

  private ManifestFiler complianceDetails;

  private List<BCReference> references = new ArrayList<BCReference>();

  private List<BCTransactionParty> parties = new ArrayList<BCTransactionParty>();

  private List<BCLeg> transportLegs = new ArrayList<BCLeg>();

  private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

  private List<BCEquipment> equipments = new ArrayList<BCEquipment>();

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
    if (this.bcTransactionLocations == null) {
      this.bcTransactionLocations = new ArrayList<BCTransactionLocation>();
    }
    this.bcTransactionLocations.add(bcTransactionLocation);
  }

  public void addGeneralComment(String comment) {
    if (this.generalComments == null) {
      this.generalComments = new ArrayList<String>();
    }
    this.generalComments.add(comment);
  }

  public void addPartyWithAccess(PartyIdentifier partyIdentifier) {
    if (this.partiesWithAccess == null) {
      this.partiesWithAccess = new ArrayList<PartyIdentifier>();
    }
    this.partiesWithAccess.add(partyIdentifier);
  }
}
