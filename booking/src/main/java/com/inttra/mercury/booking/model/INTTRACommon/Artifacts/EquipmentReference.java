package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class EquipmentReference {

	@DynamoDBTypeConvertedEnum
	private EquipmentReferenceType equipmentReferenceType;
	
	private String equipmentReferenceValue;
	
}
