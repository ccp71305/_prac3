package com.inttra.mercury.shippinginstruction.model.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.dynamo.util.DynamoSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SIDraftConverter implements DynamoDBTypeConverter<String, Object> {
    private final DynamoSupport dynamoSupport = new DynamoSupport();

    @Override
    public String convert(Object siDraftRequest) {
        return dynamoSupport.objectToString(siDraftRequest);
    }

    @Override
    public Object unconvert(String siDraftRequest) {
        return dynamoSupport.stringToObject(siDraftRequest);
    }

}
