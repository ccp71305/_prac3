package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class EquipmentContact {

	private String name;
	
	private CommunicationDetails communicationDetails;
	
}
