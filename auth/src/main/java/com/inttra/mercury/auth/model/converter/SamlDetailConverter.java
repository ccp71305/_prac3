package com.inttra.mercury.auth.model.converter;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

public class SamlDetailConverter implements DynamoDBTypeConverter<String, Map<String, String>> {

    private static final ObjectMapper om = new ObjectMapper();
    /**
     * Turns an object of type T into an object of type S.
     *
     * @param elements
     */
    @Override
    public String convert(Map<String, String> elements) {
        try {
            return om.writeValueAsString(elements);
        }
        catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Turns an object of type S into an object of type T.
     *
     * @param mappedString
     */
    @Override
    public Map<String, String> unconvert(String mappedString) {
        try {
            return om.readValue(mappedString, Map.class);
        }
        catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }
}
