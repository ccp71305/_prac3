package com.inttra.mercury.booking.carrierspotrates.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.model.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "OffersDetail")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class OffersDetail implements Expires, DynamoHashKey<String> {

    public static final String OFFER_ID_INDEX = "OFFER_ID_INDEX";

    @DynamoDBIgnore
    private String offerKey;

    @DynamoDBIgnore
    private boolean isSplitCopy;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContractTypeConverter.class)
    private Offers offers;

    @DynamoDBAttribute
    //@DynamoDBTypeConvertedEpochDate
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = OFFER_ID_INDEX)
    private String offerId;

    public OffersDetail(String offerKey, String offerId, Date expiresOn) {
        this.offerKey = offerKey;
        this.offerId = offerId;
        setExpiresOn(expiresOn);
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "offerKey")
    public String getHashKey() {
        return offerKey;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.offerKey = hashKey;
    }

    public Date getExpiresOn() {
        return this.expiresOn;
    }

    public void setExpiresOn(Date expiresOn) {
        // drop millisec precision
        expiresOn.setTime((expiresOn.getTime() / 1000) * 1000);
        this.expiresOn = expiresOn;
    }
}
