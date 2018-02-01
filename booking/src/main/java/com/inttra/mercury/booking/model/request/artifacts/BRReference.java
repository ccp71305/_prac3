package com.inttra.mercury.booking.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@JsonPropertyOrder({"referenceType", "dateFormat", "issueDate", "expiryDate"})
public class BRReference {

    @DynamoDBTypeConvertedEnum 
    private BRReferenceType referenceType;

    private String referenceValue;

    private DateFormat dateFormat;

    private String issueDate;

    private String expiryDate;
}
