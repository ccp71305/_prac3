package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class HaulagePoint {

	private HaulageParty party;
	
	private List<HaulageDate> dates = new ArrayList<HaulageDate>();

	public void addHaulageDate(HaulageDate date)
	{
		if(this.dates == null)
			this.dates = new ArrayList<HaulageDate>();

		this.dates.add(date);
	}
	
}
