package com.inttra.mercury.cam.contract.converter;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.inttra.mercury.cam.contract.model.Commitment;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Slf4j
public class CommitmentTypeConverter implements DynamoDBTypeConverter<String, List<Commitment>> {
    @Override
    public String convert(List<Commitment> commitment) {
        if (commitment != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.writeValueAsString(commitment);
            } catch (JsonProcessingException e) {
                log.error("Jason convert commitment to string", e);
            }
        }
        return "[]";
    }

    @Override
    public List<Commitment> unconvert(String jsonInString) {
        if (jsonInString != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                CollectionType collectionType = TypeFactory.defaultInstance().constructCollectionType(List.class, Commitment.class);
                return mapper.readValue(jsonInString, collectionType);
            } catch (IOException e) {
                log.error("Jason convert string to commitment", e);
            }
        }
        return Collections.emptyList();
    }
}
