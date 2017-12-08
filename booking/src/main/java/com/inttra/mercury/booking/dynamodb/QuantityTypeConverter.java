package com.inttra.mercury.booking.dynamodb;

import javax.measure.Quantity;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.booking.util.QuantitySupport;

public class QuantityTypeConverter implements DynamoDBTypeConverter<String, Quantity<?>> {

	@Override
	public String convert(Quantity<?> quantity) {
		return QuantitySupport.toString(quantity);
	}

	@Override
	public Quantity<?> unconvert(String s) {
		return QuantitySupport.fromString(s);
	}
	
}
