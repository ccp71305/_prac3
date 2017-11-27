package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class StructuredAddress {

	private String street;
	
	private String city;
	
	private String postalCode;
	
	private String state;
	
	private Country country;
	
}
