package com.inttra.mercury.sso.common.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.google.common.base.Strings;
import com.inttra.mercury.dynamo.converter.DateToEpochSecond;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeSerializer;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.dynamo.respository.TimeToLive;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.utils.sso.DynamoDBJsonToMapConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import static com.inttra.mercury.sso.oauth.common.Constants.DESTINATION_URL;

@Data
@JsonIgnoreProperties(ignoreUnknown=true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBTable(tableName = "sso_message_detail")
public class SSOMessageDetail implements TimeToLive, DynamoHashAndSortKey<String, String> {

    @DynamoDBHashKey(attributeName = "messageId")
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
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    private OffsetDateTime createdDateUtc;


    @Override
    @JsonIgnore
    public String getHashKey() {
        return messageId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.messageId = hashKey;
    }

    @Override
    @JsonIgnore
    public String getSortKey() {
        return this.messageType;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.messageType = sortKey;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getDestinationUrl() {
        if(details != null && !details.isEmpty()) {
            return details.getOrDefault(DESTINATION_URL, null);
        }
        return null;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getEncodedDestinationUrl() {
        return Strings.nullToEmpty(URLEncoder.encode(
            Base64.getEncoder().encodeToString(getDestinationUrl().getBytes(StandardCharsets.UTF_8))));
    }
}
