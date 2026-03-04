package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.ChargeReferenceType;
import lombok.Data;

@Data
@DynamoDbBean
public class ChargeReference {
    private ChargeReferenceType referenceType;

    private String value;
}
