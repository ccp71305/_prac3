package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Address {

    @Min(1)
    @Max(35)
    private String unstructuredAddress01;

    @Min(1)
    @Max(35)
    private String unstructuredAddress02;

    @Min(1)
    @Max(35)
    private String unstructuredAddress03;

    @Min(1)
    @Max(35)
    private String unstructuredAddress04;

    @Min(1)
    @Max(35)
    private String street01;

    @Min(1)
    @Max(35)
    private String street02;

    @Min(1)
    @Max(35)
    private String city;

    private String state;

    @Min(1)
    @Max(17)
    private String postalCode;

    @Min(2)
    @Max(2)
    private Country country;
}
