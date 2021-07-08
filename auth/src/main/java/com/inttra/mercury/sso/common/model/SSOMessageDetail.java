package com.inttra.mercury.sso.common.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.converter.DateToEpochSecond;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.dynamo.respository.TimeToLive;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.utils.sso.DynamoDBJsonToMapConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown=true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBTable(tableName = "sso_message_detail")
public class SSOMessageDetail implements TimeToLive, DynamoHashAndSortKey<String, String> {

    @DynamoDBHashKey(attributeName = "hashKey")
    @NotEmpty
    private String messageId;

    @DynamoDBAttribute
    @NotEmpty
    private String authenticationProviderId;

    @DynamoDBTypeConvertedEnum
    @NotEmpty
    private SSOType ssoType;

    @DynamoDBRangeKey(attributeName = "messageType")
    @NotEmpty
    private String messageType;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DynamoDBJsonToMapConverter.class)
    private Map<String, String> details;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime createdDateUtc;


    @Override
    public String getHashKey() {
        return messageId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.messageId = hashKey;
    }

    @Override
    public String getSortKey() {
        return this.messageType;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.messageType = sortKey;
    }
}
