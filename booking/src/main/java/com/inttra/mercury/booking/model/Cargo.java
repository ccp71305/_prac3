package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Cargo {
	
	private List<OuterPackage> lines = new ArrayList<OuterPackage>();
	
	public void addLine(OuterPackage line) {
		lines.add(line);
	}

}
