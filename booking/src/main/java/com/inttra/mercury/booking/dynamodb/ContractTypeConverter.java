package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;

import java.io.IOException;

public class ContractTypeConverter implements DynamoDBTypeConverter<String,Object> {


    @Override
    public Object unconvert(String s) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(s,BookingRequestContract.class);
        } catch (Exception e) {

        }

        try {
            return mapper.readValue(s,BookingConfirmContract.class);
        } catch (Exception e) {

        }

        return null;
    }

    @Override
    public String convert(Object contract) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        mapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(contract);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        return null;
    }
}
