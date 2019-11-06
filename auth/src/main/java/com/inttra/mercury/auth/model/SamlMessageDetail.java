package com.inttra.mercury.auth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.converter.SamlDetailConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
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
public class SamlMessageDetail implements DynamoTTL, DynamoHashAndSortKey<String, String> {

    @DynamoDBHashKey(attributeName = "hashKey")
    private String hashKey;

    @DynamoDBRangeKey(attributeName = "entityId")
    private String entityId;

    @DynamoDBAttribute
    private String messageType;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = SamlDetailConverter.class)
    private Map<String, String> details;

    @DynamoDBAttribute(attributeName = DynamoTTL.TTL_ON_ATTRIBUTE_NAME)
    private Long ttlInEpochSeconds;

    @Override
    public String getSortKey() {
        return entityId;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.setEntityId(sortKey);
    }
}
