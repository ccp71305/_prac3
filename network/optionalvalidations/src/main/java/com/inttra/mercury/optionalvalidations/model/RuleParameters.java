package com.inttra.mercury.optionalvalidations.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;

import java.util.List;

/**
 * Rule parameters for optional validation.
 * Uses AWS SDK 2.x Enhanced Client annotations.
 */
@Data
@DynamoDbBean
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleParameters {

    private List<ChargeType> chargeTypes;

    @DynamoDbConvertedBy(ListOfChargeTypeConverter.class)
    public List<ChargeType> getChargeTypes() {
        return chargeTypes;
    }
}
