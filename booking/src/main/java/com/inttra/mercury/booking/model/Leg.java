package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Leg {
	
	@DynamoDBTypeConvertedEnum
	private TransportStage stage;
	
	private String carrierScac;
	
	@DynamoDBTypeConvertedEnum
	private TransportMode mode;
	
	@DynamoDBTypeConvertedEnum
	private TransportMeans means;
	
	private TransportVessel vessel;
	
	private String serviceName;
	
	private String conveyanceNumber;
	
	private LocationDetails startLocation;
	
	private LocationDetails endLocation;

}
