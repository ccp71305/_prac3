package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class Request {

	private List<Reference> references = new ArrayList<Reference>();
	
	private Transport transport;
	
	private Cargo cargo;
	
	private List<Equipment> equipments = new ArrayList<Equipment>();
	
}
