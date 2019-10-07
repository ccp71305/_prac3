package com.inttra.mercury.auth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.converter.SamlDetailConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown=true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBTable(tableName = "samlmessagedetail")
public class SamlMessageDetail implements DynamoTTL,  DynamoHashKey<String> {

    @DynamoDBHashKey(attributeName = "hashKey")
    public String hashKey;

    @DynamoDBAttribute
    public String messageType;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = SamlDetailConverter.class)
    public Map<String, String> details;

    @DynamoDBAttribute(attributeName = DynamoTTL.TTL_ON_ATTRIBUTE_NAME)
    private Long ttlInEpochSeconds;
}
