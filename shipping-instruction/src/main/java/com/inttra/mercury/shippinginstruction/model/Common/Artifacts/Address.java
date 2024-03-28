package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class Address {
    public static final String ERROR_999990 = "999990";

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress01;

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress02;

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress03;

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress04;

    @Size(max = 35, message = ERROR_999990)
    private String street01;

    @Size(max = 35, message = ERROR_999990)
    private String street02;

    @Size(max = 35, message = ERROR_999990)
    private String city;

    @Size(max = 35, message = ERROR_999990)
    private String state;

    @Size(max = 17, message = ERROR_999990)
    private String postalCode;

    @Valid
    private Country country;
}
