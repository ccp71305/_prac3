package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class OuterPackage {

	private PackageDetails packageDetails;
	
	private ReeferDetails reeferDetails;
	
	private List<InnerPackage> innerPackages = new ArrayList<InnerPackage>();
	
	public void addInnerPackage(InnerPackage innerPackage) {
		innerPackages.add(innerPackage);
	}
}
