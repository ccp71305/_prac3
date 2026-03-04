package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.PaymentTermType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@DynamoDbBean
public class Charge {
    private String chargeType;

    private PaymentTermType paymentTermType;

    private double amount;

    private String currentType;

    private List<ChargeReference> chargeReferences;

    private List<ChargeLocation> chargeLocations;
}
