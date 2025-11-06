package com.inttra.mercury.auth.model;

import com.inttra.mercury.auth.model.converter.TokenConverter;
import com.inttra.mercury.cloudsdk.database.annotation.DynamoDBStream;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.StreamViewType;

/**
 * Token wrapper entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "token")
@DynamoDBStream(StreamViewType.NEW_IMAGE)
@DynamoDbBean
public class TokenWrapper {

    public static final String TOKEN_PRINCIPAL_ID = "token_principal_id_index";

    private String hashKey;

    private String principalId;

    @lombok.Getter(lombok.AccessLevel.NONE) // has custom business logic for this getter field
    private Token token;

    private long expiresOn;

    private String principalDetails;
    
    @TTL(name="ttl")
    private Long ttl;

    public TokenWrapper(Token token) {
        this.hashKey = token.getAccessToken();
        if (token.getClientId() != null) {
            this.principalId = token.getClientId();
        } else {
            this.principalId = String.valueOf(token.getUserId());
        }
        // set the ttl as 1 (20*60*60) day after the expiredtime
        this.ttl = token.getExpirationDateInEpocSecond() + (72000L);
        this.token = token;
        this.principalDetails = token.getPrincipalDetails();
    }

    /**
     * Returns the partition key (access token hash).
     *
     * @return the hash key
     */
    @DynamoDbPartitionKey
    @DynamoDbAttribute("hashKey")
    public String getHashKey() {
        return hashKey;
    }

    /**
     * GSI partition key for token_principal_id_index.
     *
     * @return the principal ID
     */
    @GsiConfig(
        indexName = TOKEN_PRINCIPAL_ID,
        projection = ProjectionType.KEYS_ONLY
    )
    @DynamoDbSecondaryPartitionKey(indexNames = TOKEN_PRINCIPAL_ID)
    public String getPrincipalId() {
        return principalId;
    }

    /**
     * Token object with custom converter.
     * Sets principal details before returning.
     *
     * @return the token
     */
    @DynamoDbConvertedBy(TokenConverter.class)
    public Token getToken() {
        if (token != null) {
            token.setPrincipalDetails(this.principalDetails);
        }
        return token;
    }
}
