package com.inttra.mercury.rates.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Location {
    private int locationId;

    private String unloCode;

    private int countryId;

    private String continent;

    private String locationName;

    private String subdivisionName;

    private String countryName;
}
