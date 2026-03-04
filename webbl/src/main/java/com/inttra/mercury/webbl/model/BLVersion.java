package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.cloudsdk.database.annotation.DynamoDBStream;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import software.amazon.awssdk.services.dynamodb.model.StreamViewType;

import java.util.Date;

@DynamoDbBean
@DynamoDBStream(StreamViewType.KEYS_ONLY)
@Table(name = "bill_of_lading")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BLVersion implements Expires {

    public static final String INTTRA_REFERENCE_NUMBER_INDEX = "INTTRA_REFERENCE_NUMBER_INDEX";
    private String id;
    private String sequenceNumber;
    private String blInttraReferenceNumber;
    private String carrierId;
    private String requestorId;
    private String shipperId;
    private String bookingNumber;
    private String blNumber;
    private String message;
    private Date expiresOn;

    public BLVersion(String id, String state, Date expiresOn, String inttraReferenceNumber) {
        this.id = id;
        this.sequenceNumber = String.format("m_%d_%s_%s", System.currentTimeMillis(), state,
                Strings.nullToEmpty(inttraReferenceNumber));
        setExpiresOn(expiresOn);
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("sequenceNumber")
    public String getSequenceNumber() {
        return sequenceNumber;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public String getId() {
        return id;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = {INTTRA_REFERENCE_NUMBER_INDEX})
    public String getBlInttraReferenceNumber() {
        return blInttraReferenceNumber;
    }

    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    @Override
    public Date getExpiresOn() {
        return this.expiresOn;
    }
}
