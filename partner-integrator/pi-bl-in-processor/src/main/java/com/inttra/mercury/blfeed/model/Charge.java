package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.blfeed.model.types.PaymentTermType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Charge {
    private String chargeType;

    private PaymentTermType paymentTermType;

    private double amount;

    private String currentType;

    private List<ChargeReference> chargeReferences;

    private List<ChargeLocation> chargeLocations;
}
