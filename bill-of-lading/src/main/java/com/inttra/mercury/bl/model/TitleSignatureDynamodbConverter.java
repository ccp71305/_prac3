package com.inttra.mercury.bl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class TitleSignatureDynamodbConverter implements DynamoDBTypeConverter<String, List<TitleSignature>> {
    @Override
    public String convert(List<TitleSignature> objects) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(objects);
        } catch (JsonProcessingException e) {
            log.warn("not able to write json", e);
        }
        return null;
    }

    @Override
    public List<TitleSignature> unconvert(String objectsString) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(objectsString, new TypeReference<List<TitleSignature>>(){});
        } catch (Exception e) {
            log.warn("not able to write json", e);
        }
        return null;
    }
}
