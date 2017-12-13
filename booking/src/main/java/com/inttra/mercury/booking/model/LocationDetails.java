package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class LocationDetails {

	@DynamoDBTypeConvertedEnum
	private LocationType locationType;
	
	private Location location;
	
	private LocationDate locationDate;
	
}
