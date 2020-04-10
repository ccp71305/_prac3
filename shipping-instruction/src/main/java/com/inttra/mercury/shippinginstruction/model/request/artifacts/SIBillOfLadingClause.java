package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.request.types.SIBillOfLadingClauseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIBillOfLadingClause {
    @DynamoDBTypeConvertedEnum
    private SIBillOfLadingClauseType clauseType;
    private String clause;
}
