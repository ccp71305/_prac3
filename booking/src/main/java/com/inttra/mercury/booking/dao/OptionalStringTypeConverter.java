package com.inttra.mercury.booking.dao;

import java.util.Optional;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

public class OptionalStringTypeConverter implements DynamoDBTypeConverter<String, Optional<String>> {

	@Override
	public String convert(Optional<String> os) {
		return os.orElse(null);
	}

	@Override
	public Optional<String> unconvert(String s) {
		return Optional.ofNullable(s);
	}


}
