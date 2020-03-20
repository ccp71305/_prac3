package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.blfeed.model.types.LocationIdentifierType;
import lombok.Data;


@Data
@DynamoDBDocument
public class ChargeLocation {

    private LocationIdentifierType identifierType;

    private String identifierValue;

    private String city;

    private String subdivision;

    private Country country;

}
