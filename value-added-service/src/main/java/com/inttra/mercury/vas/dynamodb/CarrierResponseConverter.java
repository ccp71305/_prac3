package com.inttra.mercury.vas.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.dynamo.util.DynamoSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CarrierResponseConverter implements DynamoDBTypeConverter<String, Object> {
    private final DynamoSupport dynamoSupport = new DynamoSupport();

    @Override
    public String convert(Object carrierValueAddedServiceResponse) {
        return dynamoSupport.objectToString(carrierValueAddedServiceResponse);
    }

    @Override
    public Object unconvert(String carrierValueAddedServiceResponse) {
        return dynamoSupport.stringToObject(carrierValueAddedServiceResponse);
    }

}
