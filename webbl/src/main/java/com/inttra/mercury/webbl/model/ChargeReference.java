package com.inttra.mercury.webbl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.webbl.model.types.ChargeReferenceType;
import lombok.Data;

@Data
@DynamoDBDocument
public class ChargeReference {
    private ChargeReferenceType referenceType;

    private String value;
}
