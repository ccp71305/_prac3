package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.SealIssuerType;
import lombok.Data;

@Data
@DynamoDbBean
public class ContainerSeal {
    private SealIssuerType sealIssuerType;

    private String value;
}
