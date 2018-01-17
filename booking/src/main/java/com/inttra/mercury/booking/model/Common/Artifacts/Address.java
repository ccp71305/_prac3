package com.inttra.mercury.booking.model.Common.Artifacts;

import javax.validation.Valid;
import javax.validation.constraints.Size;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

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

    @Valid
    private Country country;
}
