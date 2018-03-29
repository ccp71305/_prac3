package com.inttra.mercury.booking.model.Common.Artifacts;

import javax.validation.Valid;
import javax.validation.constraints.Size;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class Address {

    @Size(min = 1, max = 35)
    private String unstructuredAddress01;

    @Size(min = 1, max = 35)
    private String unstructuredAddress02;

    @Size(min = 1, max = 35)
    private String unstructuredAddress03;

    @Size(min = 1, max = 35)
    private String unstructuredAddress04;

    @Size(min = 1, max = 35)
    private String street01;

    @Size(min = 1, max = 35)
    private String street02;

    @Size(min = 1, max = 35)
    private String city;

    @Size(min = 1, max = 35)
    private String state;

    @Size(min = 1, max = 17)
    private String postalCode;

    @Valid
    private Country country;
}
