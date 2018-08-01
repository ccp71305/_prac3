package com.inttra.mercury.rates.domain.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty(value="ValueInDays")
    @DynamoDBAttribute(attributeName = "ValueInDays")
    private int valueInDays;

    @JsonProperty(value="Type")
    @DynamoDBAttribute(attributeName = "Type")
    @DynamoDBTypeConvertedEnum
    private FreeTimeType type;

    @JsonProperty(value="DayKind")
    @DynamoDBAttribute(attributeName = "DayKind")
    @DynamoDBTypeConvertedEnum
    private DayType dayKind;

    @JsonProperty(value="Location")
    @DynamoDBAttribute(attributeName = "Location")
    private Location location;

    @JsonProperty(value="ContainerType")
    @DynamoDBAttribute(attributeName = "ContainerType")
    private String containerType;

}
