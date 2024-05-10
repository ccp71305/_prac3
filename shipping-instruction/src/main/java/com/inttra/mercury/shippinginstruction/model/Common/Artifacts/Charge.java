package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PaymentTermType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
@JsonPropertyOrder({"chargeType", "paymentTerm", "chargeLocation"})
public class Charge {

    private ChargeType chargeType;

    private PaymentTermType paymentTerm;

    @Valid
    private Location chargeLocation;
}
