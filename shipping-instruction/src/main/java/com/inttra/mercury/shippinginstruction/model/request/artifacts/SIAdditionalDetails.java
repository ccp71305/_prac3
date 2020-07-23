package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIAdditionalDetails {
    private String routingInstructions;
    private String creationMethod;
    private String productVersion;
    private String transactionVersion;
    private String transactionFormat;
    private String transactionFormatVersion;
    private SISubscriptionDetail subscriptionDetail;
}
