package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import javax.measure.Quantity;
import javax.measure.quantity.Mass;
import javax.measure.quantity.Volume;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.dynamodb.QuantityTypeConverter;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Equipment {

	private int count;
	
	private EquipmentIdentifier identifier;
	
	private EquipmentType type;
	
	@DynamoDBTypeConvertedEnum
	private EquipmentSupplierType supplier;
	
	@DynamoDBTypeConvertedEnum
	private ServiceType service;
	
	private Boolean full;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Mass> netWeight;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Volume> netVolume;
	
	private List<EquipmentReference> references = new ArrayList<EquipmentReference>();
	
	private String commments;
	
	private ReeferDetails reeferDetails;
	
	private SpecialServices specialServices;
	
	private OutOfGaugeDetails outOfGaugeDetails;
	
	private EquipmentHaulage haulage;
	
	public void addReference(EquipmentReference reference) {
		references.add(reference);
	}
}
