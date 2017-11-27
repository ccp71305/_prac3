package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Transport {

	private List<Leg> legs = new ArrayList<Leg>();
	
	public void addLeg(Leg leg) {
		legs.add(leg);
	}
	
}
