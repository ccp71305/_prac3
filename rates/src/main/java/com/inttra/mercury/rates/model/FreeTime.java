package com.inttra.mercury.rates.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.inttra.mercury.rates.model.FreeTimeType;
import com.inttra.mercury.rates.model.DayType;
import com.inttra.mercury.rates.model.Location;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class FreeTime {

    @DynamoDBAttribute(attributeName = "valueInDays")
    private int valueInDays;

    @DynamoDBAttribute(attributeName = "type")
    @DynamoDBTypeConvertedEnum
    private FreeTimeType type;

    @DynamoDBAttribute(attributeName = "dayKind")
    @DynamoDBTypeConvertedEnum
    private DayType dayKind;

    @DynamoDBAttribute(attributeName = "location")
    private Location location;

    @DynamoDBAttribute(attributeName = "containerType")
    private String containerType;

}
