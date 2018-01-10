package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.Size;

import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class Country {
    private CountryCodeType countryCodeType;


    @Size(max = 70)
    private String country;
}
