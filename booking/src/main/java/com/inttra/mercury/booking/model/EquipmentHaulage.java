package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class EquipmentHaulage {

	@DynamoDBTypeConvertedEnum
	private HaulageArrangementType arrangement;
	
	private List<HaulagePoint> points = new ArrayList<HaulagePoint>();
	
	public void addPoint(HaulagePoint point) {
		points.add(point);
	}
	

}
