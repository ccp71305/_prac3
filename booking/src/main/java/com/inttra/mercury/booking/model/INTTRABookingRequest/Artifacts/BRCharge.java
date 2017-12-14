package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ChargeLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ChargeParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BRCharge {
  private ChargeType chargeType;
  private PaymentTermType paymentTerm;
  private ChargeParty chargeParty;
  private ChargeLocation chargeLocation;
}
