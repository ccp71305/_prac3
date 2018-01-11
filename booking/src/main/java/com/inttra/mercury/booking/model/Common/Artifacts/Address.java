package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Address {

    @Size(max = 35)
    private String unstructuredAddress01;

    @Size(max = 35)
    private String unstructuredAddress02;

    @Size(max = 35)
    private String unstructuredAddress03;

    @Size(max = 35)
    private String unstructuredAddress04;

    @Size(max = 35)
    private String street01;

    @Size(max = 35)
    private String street02;

    @Size(max = 35)
    private String city;

    @Size(max = 35)
    private String state;

    @Size(max = 17)
    private String postalCode;

    private Country country;
}
