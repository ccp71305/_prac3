package com.inttra.mercury.booking.model.confirmation.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCCharge {

    private ChargeType chargeType;
    private String chargeNote;
}
