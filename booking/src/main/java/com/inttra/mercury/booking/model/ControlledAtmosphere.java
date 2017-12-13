package com.inttra.mercury.booking.model;

import javax.measure.Quantity;
import javax.measure.quantity.Dimensionless;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.dynamodb.QuantityTypeConverter;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ControlledAtmosphere {

	@DynamoDBTypeConvertedEnum
	private ControlledAtmosphereGasType gasType;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Dimensionless> perecentage;
	
}
