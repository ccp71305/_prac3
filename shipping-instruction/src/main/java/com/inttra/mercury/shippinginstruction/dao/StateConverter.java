package com.inttra.mercury.shippinginstruction.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.shippinginstruction.model.SIState;

import java.io.IOException;

public class StateConverter extends JsonDeserializer<SIState> implements DynamoDBTypeConverter<String, SIState> {

    private static final ObjectMapper om = new ObjectMapper();

    static {
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public String convert(SIState object) {
        try {
            return om.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            return "";
        }
    }

    @Override
    public SIState unconvert(String value) {
        if (value == null) {
            return null;
        }
        try {
            return SIState.valueOf(value);
        } catch (IllegalArgumentException e) {
            switch (value) {
                case "BookingRequest":
                    return SIState.ORIGINAL;
                case "BookingAmendment":
                    return SIState.REPLACE;
                default:
                    return null;
            }
        }
    }

    @Override
    public SIState deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        return unconvert(p.getText());
    }
}
