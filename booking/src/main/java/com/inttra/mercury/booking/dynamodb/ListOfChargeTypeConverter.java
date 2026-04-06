package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.util.JsonSupport;

import java.util.List;
import java.util.stream.Collectors;

public class ListOfChargeTypeConverter implements DynamoDBTypeConverter<String, List<ChargeType>> {

	@Override
	public String convert(List<ChargeType> object) {
		return JsonSupport.toJson(object);
	}

	@Override
	public List<ChargeType> unconvert(String object) {
		List<String> ss =  JsonSupport.fromJson(object, List.class);
		return ss.stream()
				.map(x -> ChargeType.valueOf(x))
				.collect(Collectors.toList());
	}


}
