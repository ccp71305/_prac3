package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PartyIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class BRProperties {

  private String senderID;

  private String payloadID;

  private Date messageDate;

  private Date creationDate;

  private String inttraReference;

  private String currentVersionIdentifier;

  private BigInteger transactionSequence;

  private BookingRequestStateType bookingState;

  private String bookingId;

  private String carrierReferenceNumber;

  private String shipmentId;

  private Contact transactionContact;

  private String contractVersion;

  private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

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

  private ManifestFiler complianceDetails;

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
}
