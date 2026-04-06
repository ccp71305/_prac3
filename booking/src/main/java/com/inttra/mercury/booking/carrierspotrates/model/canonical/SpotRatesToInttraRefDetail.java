package com.inttra.mercury.booking.carrierspotrates.model.canonical;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.model.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "SpotRatesToInttraRefDetail")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class SpotRatesToInttraRefDetail implements Expires, DynamoHashKey<String> {

    public static final String SPOT_RATE_ID_INDEX = "SPOT_RATE_ID_INDEX";
    public static final String INTTRA_REFERENCE_INDEX = "INTTRA_REFERENCE_INDEX";

    @DynamoDBIgnore
    private String spotRateLinkKey;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBAttribute
    private String carrierId;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = INTTRA_REFERENCE_INDEX)
    private String inttraReference;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = SPOT_RATE_ID_INDEX)
    private String spotRateId;

    @DynamoDBAttribute
    private String priceId;

    public SpotRatesToInttraRefDetail(String spotRateLinkKey, Date expiresOn) {
        this.spotRateLinkKey = spotRateLinkKey;
        setExpiresOn(expiresOn);
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "spotRateLinkKey")
    public String getHashKey() {
        return spotRateLinkKey;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.spotRateLinkKey = hashKey;
    }

    public Date getExpiresOn() {
        return this.expiresOn;
    }

    public void setExpiresOn(Date expiresOn) {
        expiresOn.setTime((expiresOn.getTime() / 1000) * 1000);
        this.expiresOn = expiresOn;
    }
}
