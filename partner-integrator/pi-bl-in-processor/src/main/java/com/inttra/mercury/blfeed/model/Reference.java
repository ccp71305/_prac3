package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.blfeed.model.types.DateFormat;
import com.inttra.mercury.blfeed.model.types.ReferenceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class Reference {
    @DynamoDBTypeConvertedEnum
    private ReferenceType referenceType;

    private String referenceValue;

    private DateFormat dateFormat;

    private String issueDate;

    private String expiryDate;
}
