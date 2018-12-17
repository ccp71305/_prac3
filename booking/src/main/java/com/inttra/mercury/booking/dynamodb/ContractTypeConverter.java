package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;

public class ContractTypeConverter implements DynamoDBTypeConverter<String, Contract> {

	private static final ObjectMapper om = new ObjectMapper();
	static {
		om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
		SimpleModule module = new SimpleModule();
		module.addDeserializer(BookingState.class, new BookingStateConverter());
		om.registerModule(module);
	}

    @Override
    public Contract unconvert(String s) {
    	try {
    		String[] parts = s.split(":", 2);
    		Class<?> clazz = Class.forName(parts[0]);

			if (DeclineMessage.class == clazz) {
				clazz = DeclineReplaceMessage.class;
			}
				
    		return (Contract)om.readValue(parts[1], clazz);
    	}
    	catch (Exception e) {
    		throw new IllegalArgumentException(e);
    	}
    }

    @Override
    public String convert(Contract contract) {
    	try {
    		return String.format("%s:%s", contract.getClass().getName(), om.writeValueAsString(contract));
    	}
    	catch (Exception e) {
    		throw new IllegalArgumentException(e);
    	}
    }
}
