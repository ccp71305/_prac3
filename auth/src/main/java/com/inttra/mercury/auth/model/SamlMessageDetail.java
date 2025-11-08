package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.converter.SamlDetailConverter;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnoreNulls;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.util.Map;

/**
 * SAML message detail entity with a composite key (hashKey + entityId) and TTL support.
 * Stores SAML message state with automatic expiration.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "samlmessagedetail")
@DynamoDbBean
public class SamlMessageDetail {

    private String hashKey;
    private String entityId;
    private String messageType;
    private Map<String, String> details;
    @TTL(name="ttl")
    private Long ttlInEpochSeconds;

    @DynamoDbPartitionKey
    public String getHashKey() {
        return hashKey;
    }

    @DynamoDbSortKey
    public String getEntityId() {
        return entityId;
    }
    
    @DynamoDbIgnoreNulls
    @DynamoDbConvertedBy(SamlDetailConverter.class)
    public Map<String, String> getDetails() {
        return details;
    }

    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    @DynamoDbAttribute("ttl")
    public Long getTtlInEpochSeconds() {
        return ttlInEpochSeconds;
    }
}
