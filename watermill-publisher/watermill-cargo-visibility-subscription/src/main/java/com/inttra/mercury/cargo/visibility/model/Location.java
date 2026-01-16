package com.inttra.mercury.cargo.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkservices.geography.model.Country;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {

    @DynamoDBTypeConvertedEnum
    private LocationType locationType;

    private List<LocationDate> locationDates;

    @DynamoDBTypeConvertedEnum
    private LocationIdentifierType identifierType;

    private String identifierValue;

    private String city;

    private String subdivision;

    @DynamoDBIgnore
    private Country country;

    private String locationSystemLiteral;

    private String locationResolvedAlias;
}
