package com.inttra.mercury.vas.model.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.vas.dynamodb.CarrierResponseConverter;
import com.inttra.mercury.vas.dynamodb.InttraValueAddedServiceResponseConverter;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = DynamoDBValueAddedService.TABLE_NAME)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class DynamoDBValueAddedService implements DynamoHashKey<String> {
    public static final String TABLE_NAME = "ValueAddedService";

    @DynamoDBHashKey(attributeName = "id")
    private String hashKey;

    @DynamoDBAttribute
    private String scacCode;

    @DynamoDBTypeConverted(converter = CarrierResponseConverter.class)
    private Object carrierResponse;

    @DynamoDBTypeConverted(converter = InttraValueAddedServiceResponseConverter.class)
    private ValueAddedServiceResponse inttraResponse;
}
