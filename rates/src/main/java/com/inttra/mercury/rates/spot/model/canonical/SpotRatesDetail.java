package com.inttra.mercury.rates.spot.model.canonical;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.rates.spot.dynamodb.DateToEpochSecond;
import com.inttra.mercury.rates.spot.dynamodb.Expires;
import com.inttra.mercury.rates.spot.dynamodb.SpotRatesConverter;
import com.inttra.mercury.rates.spot.model.Audit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "SpotRatesDetail")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class SpotRatesDetail implements Expires, DynamoHashKey<String> {

    public static final String SPOT_RATE_ID_INDEX = "SPOT_RATE_ID_INDEX";

    @DynamoDBIgnore
    private String spotRateKey;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBAttribute
    private String carrierScac;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = SpotRatesConverter.class)
    private SpotRates spotRates;

    @DynamoDBAttribute
    private String carrierResponse;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = SPOT_RATE_ID_INDEX)
    private String spotRateId;

    public SpotRatesDetail(String spotRateKey, String spotRateId, Date expiresOn) {
        this.spotRateKey = spotRateKey;
        this.spotRateId = spotRateId;
        setExpiresOn(expiresOn);
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "spotRateKey")
    public String getHashKey() {
        return spotRateKey;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.spotRateKey = hashKey;
    }

    public Date getExpiresOn() {
        return this.expiresOn;
    }

    public void setExpiresOn(Date expiresOn) {
        //drop milli sec precision
        expiresOn.setTime((expiresOn.getTime() / 1000) * 1000);
        this.expiresOn = expiresOn;
    }
}

