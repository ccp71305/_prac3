package com.inttra.mercury.pi.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.pi.model.types.SealIssuerType;
import lombok.Data;

@Data
@DynamoDBDocument
public class ContainerSeal {
    private SealIssuerType sealIssuerType;

    private String value;
}
