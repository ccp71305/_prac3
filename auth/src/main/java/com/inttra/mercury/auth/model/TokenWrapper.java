package com.inttra.mercury.auth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.inttra.mercury.auth.model.converter.TokenConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Data;

/**
 *
 */
@Data
@DynamoDBTable(tableName = "token")
public class TokenWrapper implements DynamoHashKey<String> {

    public static final String TOKEN_PRINCIPAL_ID = "token_principal_id_index";

    @DynamoDBHashKey(attributeName = "hashKey")
    public String hashKey;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = TOKEN_PRINCIPAL_ID)
    private String principalId;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = TokenConverter.class)
    Token token;

    @DynamoDBAttribute
    private long expiresOn;

    @DynamoDBAttribute
    private String principalDetails;

    @DynamoDBAttribute
    private Long ttl;

    public TokenWrapper() {
    }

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

    public Token getToken(){
        this.token.setPrincipalDetails(this.principalDetails);
        return token;
    }

    @Override
    public String getHashKey() {
        return hashKey;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.hashKey = hashKey;   
    }
}
