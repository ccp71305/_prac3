package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Location {

	private LocationIdentifier identifier;
	
	private String city;
	
	private String subdivision;
	
	private Country country;
	
	private String locationSystemLiteral;
	
}
