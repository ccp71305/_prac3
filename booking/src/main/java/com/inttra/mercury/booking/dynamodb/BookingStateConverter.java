package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.model.BookingState;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class BookingStateConverter extends JsonDeserializer<BookingState> implements DynamoDBTypeConverter<String, BookingState> {

    private static final ObjectMapper om = new ObjectMapper();
    static {
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public String convert(BookingState object) {
        try {
            return om.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Error converting BookingState to String", e);
            return "";
        }
    }

    @Override
    public BookingState unconvert(String value) {
        if (value == null) {
            return null;
        }
        try {
            return BookingState.valueOf(value);
        } catch (IllegalArgumentException e) {
            switch (value) {
                case "BookingRequest":
                    return BookingState.REQUEST;
                case "BookingAmendment":
                    return BookingState.AMEND;
                case "BookingCancelled":
                    return  BookingState.CANCEL;
                default:
                    return  null;
            }
        }
    }

	@Override
	public BookingState deserialize(JsonParser p, DeserializationContext ctxt)
			throws IOException, JsonProcessingException {
		return unconvert(p.getText());
	}
    
    
}
