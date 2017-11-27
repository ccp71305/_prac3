package com.inttra.mercury.booking.model;

import javax.measure.Quantity;
import javax.measure.quantity.Length;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.inttra.mercury.booking.dynamodb.QuantityTypeConverter;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class OutOfGaugeDetails {

	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Length> length;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Length> width;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Length> depth;
	
}
