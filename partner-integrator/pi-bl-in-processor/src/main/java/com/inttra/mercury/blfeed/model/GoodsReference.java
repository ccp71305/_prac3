package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.blfeed.model.types.DateFormat;
import com.inttra.mercury.blfeed.model.types.GoodsReferenceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class GoodsReference {

    @DynamoDBTypeConvertedEnum
    private GoodsReferenceType type;

    private String value;

    @DynamoDBTypeConvertedEnum
    private DateFormat dateFormat;

    private String issueDate;

    private String expiryDate;

}
