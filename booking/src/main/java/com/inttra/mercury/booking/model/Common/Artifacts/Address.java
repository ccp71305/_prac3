package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Address {

	private String unstructuredAddress01;

	private String unstructuredAddress02;

	private String unstructuredAddress03;

	private String unstructuredAddress04;
	
	private String street01;

	private String street02;

	private String city;

	private String state;

	private String postalCode;

	private String country;

	private CountryCodeType countryCodeType;
	
}
