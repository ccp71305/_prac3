package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@JsonPropertyOrder({ "chargeType","paymentTerm","chargeLocation"})
public class Charge {

    private ChargeType chargeType;

    private PaymentTermType paymentTerm;

    @Valid
    private ChargeLocation chargeLocation;
}
