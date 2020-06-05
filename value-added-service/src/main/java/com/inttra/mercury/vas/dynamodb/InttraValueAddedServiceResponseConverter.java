package com.inttra.mercury.vas.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.util.DynamoSupport;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InttraValueAddedServiceResponseConverter implements DynamoDBTypeConverter<String, ValueAddedServiceResponse> {
    private final DynamoSupport dynamoSupport;

    @Inject
    public InttraValueAddedServiceResponseConverter(DynamoSupport dynamoSupport) {
        this.dynamoSupport = dynamoSupport;
    }

    @Override
    public String convert(ValueAddedServiceResponse inttraValueAddedServiceResponse) {
        return dynamoSupport.objectToString(inttraValueAddedServiceResponse);
    }

    @Override
    public ValueAddedServiceResponse unconvert(String inttraValueAddedServiceResponse) {
        return dynamoSupport.stringToObject(inttraValueAddedServiceResponse);
    }
}
