package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SpecialServices {

	private StowageType stowage;
	
	private Boolean foodGradeEquipmentRequested;
	
	private Boolean fumigationRequested;
	
	private Boolean garmentOnHangersRequested;
	
	private Boolean heavyWeightTestedRequested;
	
	private Boolean cleanEquipmentRequested;
	
	private Boolean equipmentSubstituted;
	
}
