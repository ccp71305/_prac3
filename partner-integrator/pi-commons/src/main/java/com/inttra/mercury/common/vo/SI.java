package com.inttra.mercury.common.vo;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.annotation.DynamoDBStream;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "si")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBStream(StreamViewType.KEYS_ONLY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SI implements Expires, DynamoHashKey<String> {

    public static final String INTTRA_REFERENCE_NUMBER_INDEX = "INTTRA_REFERENCE_NUMBER_INDEX";

    @DynamoDBIgnore
    @ApiModelProperty
    private String id;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = INTTRA_REFERENCE_NUMBER_INDEX)
    private String siInttraReferenceNumber;

    @DynamoDBAttribute
    private String carrierId;

    @DynamoDBAttribute
    private String requestorId;

    @DynamoDBAttribute
    private String shipperId;

    @DynamoDBAttribute
    private String bookingNumber;

    @DynamoDBAttribute
    private String blNumber;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = CompressionConverter.class)
    private String message;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "id")
    public String getHashKey() {
        return id;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.id = hashKey;
    }

    @Override
    public Date getExpiresOn() {
        return this.expiresOn;
    }

    @DynamoDBAttribute
    private EnrichedAttributes enrichedAttributes;
}
