package com.inttra.mercury.booking.model.Common.Artifacts;

import javax.validation.constraints.Size;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Country {
	
	public static final String ERROR_200035 = "200035";
	
    private String countryCodeType;

    private String countryCodeValue;

    @Size(min = 1, max = 70, message = ERROR_200035)
    private String countryName;
}
