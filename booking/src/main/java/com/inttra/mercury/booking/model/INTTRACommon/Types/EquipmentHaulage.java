package com.inttra.mercury.booking.model.INTTRACommon.Types;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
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
		if(points == null)
			this.points = new ArrayList<HaulagePoint>();
		points.add(point);
	}
	

}
