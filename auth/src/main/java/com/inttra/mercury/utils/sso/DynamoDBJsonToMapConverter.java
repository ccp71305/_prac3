package com.inttra.mercury.utils.sso;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.util.JsonSupport;

import java.util.Map;

public class DynamoDBJsonToMapConverter implements DynamoDBTypeConverter<String, Map<String, String>>{
    /**
     * Turns an object of type T into an object of type S.
     *
     * @param object
     */
    @Override
    public String convert(Map<String, String> object) {
        try {
            return JsonSupport.toJson(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Turns an object of type S into an object of type T.
     *
     * @param object
     */
    @Override
    public Map<String, String> unconvert(String object) {
        try {
            return JsonSupport.fromJson(object, Map.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
