package com.inttra.mercury.rates.commons.domain.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class FreeTime {
    private int valueInDays;

    @DynamoDBTypeConvertedEnum
    private FreeTimeType type;

    @DynamoDBTypeConvertedEnum
    private DayType dayKind;

    private CanonicalLocation location;

    private String containerType;
}
